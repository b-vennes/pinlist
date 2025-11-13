package pinlist.app.models

import cats.implicits.*
import monocle.syntax.all.*
import pinlist.app.services as s
import pinlist.domain.models.*

final case class Model(
    config: Config,
    services: s.All,
    tables: List[Table],
    query: Query,
    inputs: Inputs,
    page: Int,
    pageSize: Int
)

object Model:
  def initial(backend: String): Model =
    Model(
      Config("localhost:9045"),
      s.All(s.Records.real("localhost:9045")),
      Nil,
      Query(User("test"), ListName("test"), Set(), Set(), Set(), Set(), Set()),
      Inputs("", "", "", "", ""),
      0,
      20
    )

  def searchFieldUpdated(model: Model): SearchFields => Model =
    case SearchFields.ID(IDFields.Name(value)) =>
      model.focus(_.inputs.name).replace(value)
    case SearchFields.ID(IDFields.Version(value)) =>
      model.focus(_.inputs.version).replace(value)
    case SearchFields.ID(IDFields.Manufacturer(value)) =>
      model.focus(_.inputs.manufacturer).replace(value)
    case SearchFields.ID(IDFields.Year(value)) =>
      model.focus(_.inputs.year).replace(value)
    case SearchFields.ID(IDFields.Notes(value)) =>
      model.focus(_.inputs.notes).replace(value)

  def fieldAddedToQuery(model: Model): IDFields => Model =
    case IDFields.Name(value) =>
      model
        .focus(_.query.names)
        .modify(_ + value)
        .focus(_.inputs.name)
        .replace("")
    case IDFields.Version(value) =>
      model
        .focus(_.query.versions)
        .modify(_ + value)
        .focus(_.inputs.version)
        .replace("")
    case IDFields.Manufacturer(value) =>
      model
        .focus(_.query.manufacturers)
        .modify(_ + value)
        .focus(_.inputs.manufacturer)
        .replace("")
    case IDFields.Year(value) =>
      value.toShortOption
        .fold(model): value =>
          model
            .focus(_.query.years)
            .modify(_ + value)
            .focus(_.inputs.year)
            .replace("")
    case IDFields.Notes(value) =>
      model
        .focus(_.query.notesFuzzy)
        .modify(_ + value)
        .focus(_.inputs.notes)
        .replace("")

  def fieldRemovedFromQuery(model: Model): IDFields => Model =
    case IDFields.Name(value) =>
      model
        .focus(_.query.names)
        .modify(_.filterNot(_ === value))
    case IDFields.Version(value) =>
      model
        .focus(_.query.versions)
        .modify(_.filterNot(_ === value))
    case IDFields.Manufacturer(value) =>
      model
        .focus(_.query.manufacturers)
        .modify(_.filterNot(_ === value))
    case IDFields.Year(value) =>
      value.toShortOption
        .fold(model): value =>
          model
            .focus(_.query.years)
            .modify(_.filterNot(_ === value))
    case IDFields.Notes(value) =>
      model
        .focus(_.query.notesFuzzy)
        .modify(_.filterNot(_ === value))
