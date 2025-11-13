package pinlist.app.components

import pinlist.app.models
import pinlist.app.models.{IDFields, Msg}
import tyrian.Html
import tyrian.Html.*

object QueryTag:

  def apply(value: IDFields): Html[Msg] =
    div(
      Classes(
        "rounded-lg p-1",
        "bg-violet-100 border-l-1 border-b-1 border-violet-300",
        "flex flex-row gap-1 justify-between items-center",
        "min-w-20"
      )
    )(
      p(value.text),
      FunButton.Icon.enabled("fa-solid fa-xmark", Msg.RemovedIDField(value))
    )
