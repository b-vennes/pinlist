package pinlist.app.models

enum SearchFields:
  case ID(value: IDFields)

object SearchFields:
  inline def idUpdated(field: IDFields): Msg.SearchFieldUpdated =
    Msg.SearchFieldUpdated(SearchFields.ID(field))
