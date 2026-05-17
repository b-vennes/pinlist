package pinlist.app.models

import pinlist.domain.models.*

enum Msg:
  case NoOp
  case Search
  case NewSearch
  case SearchFieldUpdated(field: SearchFields)
  case SearchResponse(records: List[Table])
  case AddedIDField(field: IDFields)
  case RemovedIDField(field: IDFields)
  case NextPage
  case PreviousPage
  case UpdatePageSize(size: Int)
  case SearchError(error: String)
  case SignInRequested
