package pinlist.app.models

import pinlist.app.models

enum IDFields:
  case Name(value: String)
  case Version(value: String)
  case Manufacturer(value: String)
  case Year(value: String)
  case Notes(value: String)

object IDFields:
  extension (value: IDFields)
    def text: String =
      value match
        case Name(value)         => value
        case Version(value)      => value
        case Manufacturer(value) => value
        case Year(value)         => value
        case Notes(value)        => value

  object Name:
    inline def update(value: String): Msg.SearchFieldUpdated =
      SearchFields.idUpdated(IDFields.Name(value))

  object Version:
    inline def update(value: String): Msg.SearchFieldUpdated =
      SearchFields.idUpdated(IDFields.Version(value))

  object Manufacturer:
    inline def update(value: String): Msg.SearchFieldUpdated =
      SearchFields.idUpdated(IDFields.Manufacturer(value))

  object Year:
    inline def update(value: String): Msg.SearchFieldUpdated =
      SearchFields.idUpdated(IDFields.Year(value))

  object Notes:
    inline def update(value: String): Msg.SearchFieldUpdated =
      SearchFields.idUpdated(IDFields.Notes(value))
