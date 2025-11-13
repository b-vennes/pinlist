package pinlist.app.components
import cats.implicits.*
import pinlist.app.models.Msg
import pinlist.domain.models.*
import tyrian.Html
import tyrian.Html.*

object RecordsGrid:
  def record(value: Table): Html[Msg] =
    div(
      Classes(
        "p-1",
        "border border-indigo-900 border-t-2 border-r-2",
        "rounded-md",
        "grid grid-cols-6"
      )
    )(
      div(
        p(value.name.show)
      ),
      div(
        p(value.version.getOrElse("N/A"))
      ),
      div(
        p(value.manufacturer)
      ),
      div(
        p(value.year.fold("N/A")(_.show))
      ),
      div(
        p(value.notes)
      )
    )

  def apply(page: Int, pageSize: Int, tables: List[Table]): Html[Msg] =
    div(
      Classes(
        "h-full",
        "flex flex-col justify-between gap-4"
      )
    )(
      div(Classes("flex flex-col gap-1"))(
        div(
          `class` := "p-1 grid grid-cols-6"
        )(
          p("Name"),
          p("Version"),
          p("Manufacturer"),
          p("Year"),
          p("Notes")
        ),
        div(`class` := "flex flex-col gap-1")(
          tables.map(record)
        )
      ),
      div(Classes("flex flex-row gap-1"))(
        if page > 0
        then
          div(
            FunButton.Icon.enabled("fa-solid fa-arrow-left", Msg.PreviousPage)
          )
        else
          div(
            FunButton.Icon.disabled("fa-solid fa-arrow-left")
          )
        ,
        if tables.length < pageSize
        then
          div(
            FunButton.Icon.disabled("fa-solid fa-arrow-right")
          )
        else
          div(
            FunButton.Icon.enabled("fa-solid fa-arrow-right", Msg.NextPage)
          )
      )
    )
