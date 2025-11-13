package pinlist.api.effects

import cats.effect.*
import org.typelevel.log4cats.*
import org.typelevel.log4cats.slf4j.*

trait Logging:
  def get()(using LoggerName): IO[Logger[IO]]

object Logging:
  class Slf4jLogging extends Logging:
    override def get()(using LoggerName): IO[Logger[IO]] =
      Slf4jLogger.create[IO]
