package pinlist.api.effects

import cats.effect.IO
import cats.implicits.*
import doobie.implicits.*
import pinlist.domain.models.*

trait TablesRetrieval:
  def query(query: Query): fs2.Stream[IO, Table]

object TablesRetrieval:
  final class UsingDoobie(
      transactor: doobie.Transactor[IO],
      deps: UsingDoobie.Dependencies
  ) extends TablesRetrieval:
    def inOrNothing[A: doobie.Write](
        key: String,
        values: List[A]
    ): Option[doobie.Fragment] =
      values match
        case first :: second :: rest =>
          doobie.Fragments
            .in(doobie.Fragment.const(key), first, second, rest*)
            .some
        case one :: Nil => (doobie.Fragment.const(key) ++ fr" = $one").some
        case Nil        => None

    override def query(query: Query): fs2.Stream[IO, Table] =
      for
        log <- fs2.Stream.eval:
          deps.logging.get()
        _ <- fs2.Stream.eval:
          log.info(s"Executing query $query.")
        username = User.toID(query.user)
        listname = ListName.toID(query.list)
        _ <- fs2.Stream.eval:
          log.info(s"User is '$username'. List is '$listname'.")
        userQuery <- fs2.Stream.emit:
          sql"username = $username".some
        listQuery <- fs2.Stream.emit:
          sql"listname = $listname".some
        queryFragment <- fs2.Stream.emit:
          (
            fr"SELECT name, version, manufacturer, year, notes FROM tables" ++
              doobie.Fragments.whereAndOpt(
                userQuery,
                listQuery
              ) ++
              fr" ORDER BY name"
          )
        _ <- fs2.Stream.eval:
          log.info(queryFragment.toString)
        table <- queryFragment
          .query[Table]
          .stream
          .transact(transactor)
          .onError: error =>
            fs2.Stream.eval(log.error(s"Failed! ${error.getMessage}"))
      yield table

  object UsingDoobie:
    final case class Dependencies(logging: Logging)
