package pinlist.api.db

import pinlist.domain.models.Table

final case class TableRecord(
    creator: String,
    list: String,
    table: Table
)
