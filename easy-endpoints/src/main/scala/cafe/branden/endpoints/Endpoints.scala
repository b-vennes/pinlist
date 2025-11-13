package cafe.branden.endpoints

import cats.effect.ResourceIO

final case class Endpoints[A](
    dependencies: ResourceIO[A],
    routes: List[Endpoints.Attached[?, ?, ?, A]]
)

object Endpoints:
  final case class Attached[A, B, C, D](
      endpoint: Endpoint[A, B, C],
      retrieveDependencies: ResourceIO[D] => ResourceIO[A]
  )
