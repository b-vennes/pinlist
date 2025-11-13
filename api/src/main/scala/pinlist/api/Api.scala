package pinlist.api

import cats.effect.kernel.Resource
import cats.effect.{ExitCode, IO}
import com.comcast.ip4s.*
import com.monovore.decline.Opts
import com.monovore.decline.effect.CommandIOApp
import org.http4s.HttpRoutes
import org.http4s.dsl.io.*
import org.http4s.ember.server.EmberServerBuilder
import org.http4s.server.Server
import pinlist.api.db.Database
import pinlist.api.effects.*

object Api
    extends CommandIOApp(
      "pinlist-api",
      "Pinlist API application",
      helpFlag = true,
      "0.0.1"
    ):

  final case class HttpServiceDependencies(
      logging: Logging,
      messageIn: TablesMessageBusInput,
      tablesRetrieval: TablesRetrieval
  )

  def service(deps: HttpServiceDependencies): HttpRoutes[IO] =
    HttpRoutes.of[IO]:
      case request @ POST -> Root / "upload" =>
        Endpoints.batchUpload(
          request,
          Endpoints.BatchUploadDependencies(
            deps.logging,
            deps.messageIn
          )
        )
      case request @ POST -> Root / "query" =>
        Endpoints.query(
          request,
          Endpoints.QueryDependencies(
            deps.logging,
            deps.tablesRetrieval
          )
        )

  final case class ServerDependencies(
      logging: Logging,
      messageIn: TablesMessageBusInput,
      tablesRetrieval: TablesRetrieval
  )

  def server(
      host: Host,
      port: Port,
      deps: ServerDependencies
  ): Resource[IO, Server] =
    EmberServerBuilder
      .default[IO]
      .withHost(host)
      .withPort(port)
      .withHttpApp(
        service(
          HttpServiceDependencies(
            deps.logging,
            deps.messageIn,
            deps.tablesRetrieval
          )
        ).orNotFound
      )
      .build

  def program(args: Args): IO[ExitCode] = for
    deps <- Dependencies.make(args.dbName)
    log <- deps.logging.get()
    _ <- log.info(s"Starting server at ${args.host}:${args.port}.")
    _ <- IO.race(
      server(
        args.host,
        args.port,
        ServerDependencies(deps.logging, deps.messageIn, deps.tablesRetrieval)
      ).use(_ => IO.never).void,
      Database.manage(
        Database.Dependencies(deps.tableStorage, deps.messageOut)
      )
    )
  yield ExitCode.Success

  override def main: Opts[IO[ExitCode]] = Args.opts
    .map(program)
