package pinlist.api

import cats.effect.IO
import cats.effect.std.Queue
import doobie.*
import doobie.implicits.*
import pinlist.api.effects.*
import pinlist.api.messages.*

final case class Dependencies(
    logging: Logging,
    messageIn: TablesMessageBusInput,
    messageOut: TablesMessageBusOutput,
    tablesRetrieval: TablesRetrieval,
    tableStorage: TableStorage
)

object Dependencies:
  def make(database: String): IO[Dependencies] = for
    logging = Logging.Slf4jLogging()
    log <- logging.get()
    postgres = Transactor.fromDriverManager[IO](
      "org.postgresql.Driver",
      s"jdbc:postgresql:$database",
      "postgres",
      "postgres",
      None
    )
    tableStorage <- TableStorage.UsingDoobie.make(
      postgres,
      100,
      TableStorage.UsingDoobie.Dependencies(logging)
    )
    _ <- log.info("Testing database with basic query.")
    idCount <- sql"SELECT COUNT(*) FROM tables"
      .query[Int]
      .stream
      .compile
      .count
      .transact(postgres)
    tablesRetrieval = TablesRetrieval.UsingDoobie(
      postgres,
      TablesRetrieval.UsingDoobie.Dependencies(logging)
    )
    _ <- log.info(s"Database looks good! Found $idCount IDs!")
    queue <- Queue.unbounded[IO, AddTable]
    messageIn = TablesMessageBusInput.InMemoryInput(
      queue
    )
    messageOut = TablesMessageBusOutput.InMemoryOutput(
      queue,
      TablesMessageBusOutput.InMemoryOutput.Dependencies(logging)
    )
    dependencies = Dependencies(
      logging,
      messageIn,
      messageOut,
      tablesRetrieval,
      tableStorage
    )
  yield dependencies
