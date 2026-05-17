package pinlist.app

import cats.effect.IO
import cats.implicits.*
import io.circe.syntax.*
import pinlist.app.components.*
import pinlist.app.models.*
import pinlist.domain.interface.*
import pinlist.domain.models.*
import tyrian.*
import tyrian.Html.*
import tyrian.cmds.Logger

import scala.scalajs.js.annotation.JSExportTopLevel

@JSExportTopLevel("TyrianApp")
object PinlistApp extends TyrianIOApp[Msg, Model]:

  def router: Location => Msg = Routing.none(Msg.NoOp)

  def init(flags: Map[String, String]): (Model, Cmd[IO, Msg]) =
    (
      Model.initial(flags.getOrElse("backend", "http://localhost:8080/")),
      Cmd.emit(Msg.Search)
    )

  def update(model: Model): Msg => (Model, Cmd[IO, Msg]) =
    case Msg.NoOp   => (model, Cmd.None)
    case Msg.Search =>
      (
        model,
        model.services.records.query(
          QueryRequest(
            model.query,
            model.page,
            model.pageSize
          )
        )
      )
    case Msg.SearchFieldUpdated(field) =>
      (
        Model.searchFieldUpdated(model)(field),
        Cmd.None
      )
    case Msg.AddedIDField(field) =>
      (
        Model.fieldAddedToQuery(model)(field),
        Cmd.None
      )
    case Msg.RemovedIDField(field) =>
      (
        Model.fieldRemovedFromQuery(model)(field),
        Cmd.None
      )
    case Msg.SearchResponse(tables) =>
      (
        model.copy(tables = tables),
        Logger.info("Search successful! " + tables.asJson)
      )
    case Msg.NextPage =>
      (
        model.copy(page = model.page + 1),
        Cmd.emit(Msg.Search)
      )
    case Msg.PreviousPage =>
      (
        model.copy(page = model.page - 1),
        Cmd.emit(Msg.Search)
      )
    case Msg.UpdatePageSize(size) =>
      (
        model.copy(page = 0, pageSize = size),
        Cmd.emit(Msg.Search)
      )
    case Msg.SearchError(error) =>
      (
        model,
        Logger.error(error)
      )
    case Msg.NewSearch =>
      (
        model.copy(page = 0),
        Cmd.emit(Msg.Search)
      )
    case Msg.SignInRequested =>
      (
        model,
        Nav.loadUrl("")
      )

  def view(model: Model): Html[Msg] = {
    div(Classes("m-2", "flex flex-col gap-2"))(
      div(
        Classes(
          "border border-indigo-900 border-l-4 border-b-4",
          "rounded-lg",
          "flex flex-row justify-between"
        )
      )(
        p(Classes("m-2 text-2xl"))("Query me!"),
        FunButton.enabled("Sign In", Msg.SignInRequested)
      ),
      div(`class` := "grid grid-cols-3 gap-4")(
        div(
          `class` := "col-span-1 flex flex-col gap-2 rounded-lg p-2 border border-l-4 border-b-4 border-indigo-900"
        )(
          FunButton.enabled("Search", Msg.NewSearch),
          FieldContainer(
            TagField(
              "Name",
              model.inputs.name,
              "text",
              "Toy Story",
              IDFields.Name.update,
              Msg.AddedIDField(IDFields.Name(model.inputs.name))
            ),
            SavedTags(model.query.names.map(name => IDFields.Name(name.show)))
          ),
          FieldContainer(
            TagField(
              "Versions",
              model.inputs.version,
              "text",
              "CE",
              IDFields.Version.update,
              Msg.AddedIDField(IDFields.Version(model.inputs.version))
            ),
            SavedTags(
              model.query.versions.map(version =>
                IDFields.Version(version.show)
              )
            )
          ),
          FieldContainer(
            TagField(
              "Manufacturer",
              model.inputs.manufacturer,
              "text",
              "Jersey Jack",
              IDFields.Manufacturer.update,
              Msg.AddedIDField(IDFields.Manufacturer(model.inputs.manufacturer))
            ),
            SavedTags(
              model.query.manufacturers.map(m => IDFields.Manufacturer(m.show))
            )
          ),
          FieldContainer(
            TagField(
              "Year",
              model.inputs.year,
              "number",
              "2022",
              IDFields.Year.update,
              Msg.AddedIDField(IDFields.Year(model.inputs.year))
            ),
            SavedTags(model.query.years.map(y => IDFields.Year(y.show)))
          ),
          FieldContainer(
            TagField(
              "Notes",
              model.inputs.notes,
              "text",
              "located in Pins Mechanical in Austin TX",
              IDFields.Notes.update,
              Msg.AddedIDField(IDFields.Notes(model.inputs.notes))
            ),
            SavedTags(
              model.query.notesFuzzy.map(notes => IDFields.Notes(notes.show))
            )
          )
        ),
        div(
          `class` := "col-span-2 p-2 rounded-lg border border-l-4 border-b-4 border-indigo-900 h-220"
        )(
          RecordsGrid(model.page, model.pageSize, model.tables)
        )
      )
    )
  }

  def subscriptions(model: Model): Sub[IO, Msg] =
    Sub.None
