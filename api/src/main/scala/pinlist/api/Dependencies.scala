package pinlist.api

import cats.effect.IO
import cats.effect.std.Queue
import doobie.Transactor
import pinlist.api.effects.*
import pinlist.api.messages.*
import pinlist.domain.models.*
import org.flywaydb.core.Flyway

final case class Dependencies(
    logging: Logging,
    messageIn: TablesMessageBusInput,
    messageOut: TablesMessageBusOutput,
    tablesRetrieval: TablesRetrieval,
    tableStorage: TableStorage
)

object Dependencies:
  val initializeCheck = Query(
    User("initialize-test"),
    ListName("initialize-test"),
    Set(),
    Set(),
    Set(),
    Set(),
    Set()
  )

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
    flyway <- IO.blocking:
      Flyway
        .configure()
        .dataSource(s"jdbc:postgresql:$database", "postgres", "postgres")
        .load()
    tableStorage <- TableStorage.UsingDoobie.initialize(
      postgres,
      flyway,
      100,
      TableStorage.UsingDoobie.Dependencies(logging)
    )
    tablesRetrieval = TablesRetrieval.UsingDoobie(
      postgres,
      TablesRetrieval.UsingDoobie.Dependencies(logging)
    )
    _ <- log.info("Testing database with basic query.")
    values <- tablesRetrieval.query(initializeCheck).compile.count
    _ <- log.info(s"Database looks good! Found $values in check query!")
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
