package pinlist.api.db

import cats.effect.IO
import pinlist.api.effects.*
import pinlist.api.messages.*

object Database:
  final case class Dependencies(
      storage: TableStorage,
      messageBusOutput: TablesMessageBusOutput
  )

  def manage(deps: Dependencies): IO[Unit] =
    deps.messageBusOutput
      .consume: stream =>
        stream
          .evalMap:
            case AddTable(user, list, table) =>
              deps.storage.persist(
                user,
                list,
                fs2.Stream.emit(table)
              )
          .compile
          .drain
