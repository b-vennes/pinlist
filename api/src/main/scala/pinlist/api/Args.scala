package pinlist.api

import cats.implicits.*
import com.comcast.ip4s.*
import com.monovore.decline.*

final case class Args(
    host: Host,
    port: Port,
    dbName: String
)

object Args:
  given Argument[Host] = Argument.from("host"): s =>
    Host
      .fromString(s)
      .toValid("Invalid hostname.")
      .toValidatedNel

  given Argument[Port] = Argument.from("port"): s =>
    Port
      .fromString(s)
      .toValid("Invalid port number.")
      .toValidatedNel

  val opts: Opts[Args] =
    (
      Opts
        .env[Host]("PINLIST_HOST", "The host name to run the API server on.")
        .withDefault(ipv4"0.0.0.0"),
      Opts
        .env[Port](
          "PINLIST_PORT",
          "The port number to accept incoming request on."
        )
        .withDefault(port"8080"),
      Opts.env[String]("PINLIST_DB", "The database file path")
    ).mapN(Args.apply)
