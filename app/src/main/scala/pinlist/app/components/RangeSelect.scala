package pinlist.app.components

import pinlist.app.models.Msg
import tyrian.Html
import tyrian.Html.*

object RangeSelect:
  def apply(
      name: String,
      onStartChange: String => Msg,
      onEndChange: String => Msg
  ): Html[Msg] =
    div(Classes("flex flex-col gap-1"))(
      p(name),
      div(Classes("flex flex-row gap-2 flex-wrap"))(
        input(
          InputClasses.get,
          `type` := "number",
          `placeholder` := "min",
          onChange(onStartChange)
        ),
        input(
          InputClasses.get,
          `type` := "number",
          `placeholder` := "max",
          onChange(onEndChange)
        )
      )
    )
