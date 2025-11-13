package pinlist.api.effects

import cats.effect.IO
import cats.effect.std.Queue
import io.circe.syntax.*
import pinlist.api.messages.*

import scala.concurrent.duration.*

trait TablesMessageBusOutput:
  def consume(onMessages: fs2.Stream[IO, AddTable] => IO[Unit]): IO[Unit]

object TablesMessageBusOutput:
  def continueWhenNonEmpty[A]: fs2.Pipe[IO, List[A], A] = stream =>
    stream.flatMap(values =>
      if values.isEmpty then fs2.Stream.empty
      else fs2.Stream.emits(values)
    )

  class InMemoryOutput(
      queue: Queue[IO, AddTable],
      deps: InMemoryOutput.Dependencies
  ) extends TablesMessageBusOutput:
    override def consume(
        onMessages: fs2.Stream[IO, AddTable] => IO[Unit]
    ): IO[Unit] =
      for
        log <- deps.logging.get()
        _ <- onMessages(
          fs2.Stream
            .repeatEval(IO.sleep(1.seconds) *> queue.tryTakeN(None))
            .through(continueWhenNonEmpty)
            .evalTap(values => log.info("Seen " + values.asJson.noSpaces))
        )
      yield ()

  object InMemoryOutput:
    final case class Dependencies(logging: Logging)
