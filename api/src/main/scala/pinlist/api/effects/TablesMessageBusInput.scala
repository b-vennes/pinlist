package pinlist.api.effects

import cats.effect.IO
import cats.effect.std.Queue
import pinlist.api.messages.*

trait TablesMessageBusInput:
  def produce(messages: fs2.Stream[IO, AddTable]): IO[Unit]

object TablesMessageBusInput:
  final class InMemoryInput(queue: Queue[IO, AddTable])
      extends TablesMessageBusInput:
    override def produce(messages: fs2.Stream[IO, AddTable]): IO[Unit] =
      for
        messagesList <- messages.compile.toList
        failed <- queue.tryOfferN(messagesList)
        _ <-
          if failed.nonEmpty then
            IO.raiseError(Exception("Failed to enqueue all messages."))
          else IO.unit
      yield ()
