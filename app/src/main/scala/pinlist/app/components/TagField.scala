package pinlist.app.components

import pinlist.app.models.*
import tyrian.Html
import tyrian.Html.*

object TagField:
  def apply(
      name: String,
      fieldValue: String,
      inputType: String,
      placeholderValue: String,
      onInputChange: String => Msg.SearchFieldUpdated,
      onAdd: Msg.AddedIDField
  ): Html[Msg] =
    div(Classes("flex flex-col gap-1"))(
      p(name),
      div(Classes("flex flex-row gap-2 flex-wrap"))(
        input(
          InputClasses.get,
          `type` := inputType,
          `placeholder` := placeholderValue,
          onInput(onInputChange),
          value := fieldValue
        ),
        if fieldValue.nonEmpty then FunButton.enabled("Add", onAdd)
        else FunButton.disabled("Add")
      )
    )
