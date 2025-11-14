object Dependencies {
  object CatsEffect {
    val org = "org.typelevel"
    val name = "cats-effect"
    val version = "3.6.3"
  }

  object CatsMTL {
    val org = "org.typelevel"
    val name = "cats-mtl"
    val version = "1.4.0"
  }

  object Decline {
    val org = "com.monovore"
    val name = "decline-effect"
    val version = "2.5.0"
  }

  object Doobie {
    val org = "org.tpolecat"
    val version = "1.0.0-RC10"

    object Core {
      val name = "doobie-core"
    }

    object Postgresql {
      val name = "doobie-postgres"
    }
  }

  object Flyway {
    val org = "org.flywaydb"
    val version = "11.17.0"

    object Core {
      val name = "flyway-core"
    }

    object Postgresql {
      val name = "flyway-database-postgresql"
    }
  }

  object FS2 {
    object Data {
      val org = "org.gnieh"
      val version = "1.12.0"
      object CSV {
        val name = "fs2-data-csv-generic"
      }
    }
  }

  object Http4s {
    val org = "org.http4s"
    val version = "0.23.32"

    object Server {
      val name = "http4s-ember-server"
    }

    object DSL {
      val name = "http4s-dsl"
    }

    object Circe {
      val name = "http4s-circe"
    }
  }

  object Circe {
    val org = "io.circe"
    val version = "0.14.15"
    object Core {
      val name = "circe-core"
    }
    object Generic {
      val name = "circe-generic"
    }
    object Parser {
      val name = "circe-parser"
    }
  }

  object Log4Cats {
    val org = "org.typelevel"
    val name = "log4cats-slf4j"
    val version = "2.7.1"
  }

  object Slf4j {
    val org = "org.slf4j"
    val name = "slf4j-simple"
    val version = "2.0.17"
  }

  object MUnit {
    val org = "org.scalameta"
    val name = "munit"
    val version = "1.0.4"
  }

  object Tyrian {
    val org = "io.indigoengine"
    val name = "tyrian-io"
    val version = "0.14.0"
  }

  object Lepus {
    val org = "dev.hnaderi"
    val version = "0.5.7"

    object Client {
      val name = "lepus-client"
    }

    object Standard {
      val name = "lepus-std"
    }

    object Circe {
      val name = "lepus-circe"
    }
  }

  object Monocle {
    val org = "dev.optics"
    val version = "3.1.0"
    object Core {
      val name = "monocle-core"
    }
    object Macro {
      val name = "monocle-macro"
    }
  }
}
