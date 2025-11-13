package pinlist.app.components

import pinlist.app.models.Msg
import tyrian.Html
import tyrian.Html.*

object FunButton:
  object Icon:
    def enabled(icon: String, click: Msg): Html[Msg] =
      div(
        button(
          Classes(
            "border not-active:border-l-3 not-active:border-b-3 border-violet-400 hover:border-violet-600",
            "bg-violet-300 hover:bg-violet-500 active:bg-violet-700 active:mt-[2px] active:mr-[2px]",
            "rounded-lg cursor-pointer hover:bg-violet-500 active:bg-violet-700"
          ),
          onClick(click)
        )(i(Classes(icon))())
      )

    def disabled(icon: String): Html[Msg] =
      div(
        button(
          Classes(
            "border border-l-3 border-b-3 border-slate-400",
            "bg-slate-300",
            "rounded-lg cursor-not-allowed"
          )
        )(i(Classes(icon))())
      )

  def enabled(text: String, click: Msg): Html[Msg] =
    div(
      button(
        Classes(
          "border not-active:border-l-3 not-active:border-b-3 border-violet-400 hover:border-violet-600",
          "bg-violet-300 hover:bg-violet-500 active:bg-violet-700 active:mt-[2px]",
          "p-1 rounded-lg cursor-pointer hover:bg-violet-500 active:bg-violet-700"
        ),
        onClick(click)
      )(text)
    )

  def disabled(text: String): Html[Msg] =
    div(
      button(
        Classes(
          "border border-l-3 border-b-3 border-slate-400",
          "bg-slate-300",
          "p-1 rounded-lg cursor-not-allowed"
        )
      )(text)
    )
