package cafe.branden.endpoints

import cats.data.EitherT
import cats.effect.{IO, ResourceIO}
import org.http4s.Uri

final case class Endpoint[A, B, C](
    path: Uri.Path,
    shape: EndpointShape,
    handle: (A, ResourceIO[B]) => EitherT[IO, String, C]
)

object Endpoint:
  def command[A, B, C](
      path: Uri.Path,
      handle: (A, ResourceIO[B]) => EitherT[IO, String, C]
  ): Endpoint[A, B, C] =
    Endpoint(
      path,
      EndpointShape.Command,
      handle
    )

  def query[A, B, C](
      path: Uri.Path,
      handle: (A, ResourceIO[B]) => EitherT[IO, String, C]
  ): Endpoint[A, B, C] =
    Endpoint(
      path,
      EndpointShape.Query,
      handle
    )
