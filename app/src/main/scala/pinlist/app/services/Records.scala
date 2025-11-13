package pinlist.app.services

import cats.effect.IO
import io.circe.parser
import io.circe.syntax.*
import pinlist.app.models.Msg
import pinlist.domain.interface.{QueryRequest, QueryResponse}
import pinlist.domain.models.*
import tyrian.Cmd
import tyrian.http.{Body, Decoder, Http, Request}

trait Records {
  def query(request: QueryRequest): Cmd[IO, Msg]
}

object Records {
  def mock: Records = (request: QueryRequest) =>
    Cmd.Run:
      IO:
        Msg.SearchResponse(
          List(
            Table(
              "King Kong",
              Some("Pro"),
              "Stern",
              Some(2025),
              "located in Cidercade"
            ),
            Table(
              "Star Wars",
              Some("LE"),
              "Stern",
              Some(2017),
              "unknown location"
            )
          )
        )

  val handleQueryResponse: Decoder[Msg] = Decoder(
    response =>
      parser
        .parse(response.body)
        .flatMap(_.as[QueryResponse])
        .fold(
          error =>
            Msg.SearchError(
              "Failed to decode search response: " + error.getMessage()
            ),
          queryResponse => Msg.SearchResponse(queryResponse.tables)
        ),
    error => Msg.SearchError(s"Failed to request records: $error")
  )

  def real(backend: String): Records = (request: QueryRequest) =>
    Http.send(
      Request.post(
        "/api/query",
        Body.json(
          request.asJson.noSpaces
        )
      ),
      handleQueryResponse
    )
}
