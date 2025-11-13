package pinlist.api.effects

import cats.effect.IO
import cats.implicits.*
import doobie.implicits.*
import pinlist.api.db.*
import pinlist.domain.models.*

trait TableStorage:
  def persist(
      user: String,
      list: String,
      tables: fs2.Stream[IO, Table]
  ): IO[Unit]

  def remove(
      user: String,
      list: String,
      table: Table
  ): IO[Unit]

object TableStorage:
  final class UsingDoobie(
      transactor: doobie.Transactor[IO],
      batchSize: Int,
      deps: UsingDoobie.Dependencies
  ) extends TableStorage:
    override def persist(
        user: String,
        list: String,
        tables: fs2.Stream[IO, Table]
    ): IO[Unit] =
      for
        log <- deps.logging.get()
        _ <- log.info("Running database persistence step.")
        _ <- tables.chunks
          .evalTap(batch =>
            log.info(s"Persisting records with size ${batch.size}")
          )
          .evalMap: tables =>
            tables
              .map: table =>
                TableRecord(
                  user,
                  list,
                  table
                )
              .toNel
              .map(doobie.Fragments.values)
              .fold(IO.unit)(tables =>
                (fr"INSERT INTO tables " ++ tables).update.run
                  .transact(transactor)
                  .handleError: error =>
                    log.error(s"Failed to insert tables into DB: $error")
              )
          .compile
          .drain
      yield ()

    override def remove(
        user: String,
        list: String,
        table: Table
    ): IO[Unit] = for
      log <- deps.logging.get()
      _ <- log.info(s"Removing table ($user, $list, $table) from tables.")
      _ <- sql"""
        DELETE FROM tables WHERE
          username = $user AND
          listname = $list AND
          name = ${table.name} AND
          version = ${table.version} AND
          manufacturer = ${table.manufacturer} AND
          year = ${table.year} AND
          notes = ${table.notes}
      """.update.run.transact(transactor)
      _ <- log.info(s"Table ($user, $list, $table) removed.")
    yield ()

  object UsingDoobie:
    final case class Dependencies(logging: Logging)

    def tableToValue(user: User, listName: ListName, table: Table) = ???

    def make(
        transactor: doobie.Transactor[IO],
        batchSize: Int,
        deps: Dependencies
    ): IO[TableStorage] = for
      tables <- sql"SELECT tablename FROM pg_catalog.pg_tables"
        .query[String]
        .to[List]
        .transact(transactor)
      _ <-
        if tables.exists: t =>
            t === "tables"
        then IO.unit
        else
          sql"CREATE TABLE tables (username VARCHAR, listname VARCHAR, name VARCHAR, version VARCHAR, manufacturer VARCHAR, year VARCHAR, notes VARCHAR)".update.run
            .transact(transactor)
      storage = UsingDoobie(transactor, batchSize, deps)
    yield storage
