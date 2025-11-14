package pinlist.api

import cats.effect.IO
import cats.implicits.*
import fs2.data.csv.*
import fs2.data.csv.generic.semiauto.*
import io.circe.Json
import io.circe.syntax.*
import org.http4s.circe.CirceEntityCodec.*
import org.http4s.dsl.io.*
import org.http4s.multipart.Multipart
import org.http4s.{Request, Response}
import pinlist.api.effects.*
import pinlist.api.messages.*
import pinlist.domain.interface.*
import pinlist.domain.models.*

object Endpoints:

  given CsvRowDecoder[Table, String] = deriveCsvRowDecoder

  final case class BadRequestDependencies(logging: Logging)

  def badRequest(
      message: String,
      deps: BadRequestDependencies
  ): IO[Response[IO]] =
    for
      log <- deps.logging.get()
      _ <- log.debug(s"User provided a bad request: $message.")
      response = Response[IO](BadRequest)
        .withEntity(message)
    yield response

  final case class PersistErrorDependencies(logging: Logging)

  def persistError(
      message: String,
      deps: PersistErrorDependencies
  ): IO[Response[IO]] =
    for
      log <- deps.logging.get()
      _ <- log.error(s"Failed to persist data: $message")
      response = Response[IO](InternalServerError)
    yield response

  final case class BatchUploadDependencies(
      logging: Logging,
      messageIn: TablesMessageBusInput
  )

  def multipartField(multipart: Multipart[IO], name: String): IO[String] =
    multipart.parts
      .find(_.name === name.some)
      .fold(
        IO.raiseError(
          Exception(s"Failed to find multipart data field '$name'.")
        )
      ): part =>
        part.bodyText.compile.string

  def multipartFieldStream(
      multipart: Multipart[IO],
      name: String
  ): fs2.Stream[IO, String] =
    multipart.parts
      .find(_.name === name.some)
      .fold(
        fs2.Stream.raiseError[IO](
          Exception(s"Failed to find multipart data field '$name'.")
        )
      ): part =>
        part.bodyText

  def batchUpload(
      request: Request[IO],
      deps: BatchUploadDependencies
  ): IO[Response[IO]] = for
    log <- deps.logging.get()
    _ <- log.debug("Received upload request.")
    requestBody <- request
      .as[Multipart[IO]]
      .onError: error =>
        log.error(s"Failed to parse multipart body: $error")
    username <- multipartField(requestBody, "user")
    listname <- multipartField(requestBody, "list")
    _ <- log.debug(s"Received the upload request from '$username' for list '$listname'.")
    tablesStream = multipartFieldStream(requestBody, "tables")
      .through(decodeUsingHeaders[Table]())
    _ <- log.debug("Starting upload handling...")
    produceResult <- deps.messageIn
      .produce(
        tablesStream.map(table => AddTable(username, listname, table))
      )
      .attempt
    result <- produceResult.fold(
      error => persistError(
        error.getMessage(),
        PersistErrorDependencies(deps.logging)
      ),
      _ => Ok()
    )
  yield result

  final case class QueryDependencies(
      logging: Logging,
      tablesRetrieval: TablesRetrieval
  )

  def query(
      request: Request[IO],
      deps: QueryDependencies
  ): IO[Response[IO]] = for
    log <- deps.logging.get()
    requestJSON <- request
      .as[Json]
      .onError: error =>
        log.error("Failed to get JSON request body: " + error.getMessage())
    request <- requestJSON
      .as[QueryRequest]
      .liftTo[IO]
      .onError: error =>
        log.error("Failed to decode JSON body: " + error.getMessage())
    page <- deps.tablesRetrieval
      .query(request.query)
      .drop(request.page * request.pageSize)
      .take(request.pageSize)
      .compile
      .toList
      .onError: error =>
        log.error("Failed to retrieve records: " + error.getMessage())
    response <- Ok(QueryResponse(page).asJson)
  yield response
