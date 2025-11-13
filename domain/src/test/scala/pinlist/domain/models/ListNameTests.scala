package pinlist.domain.models

class ListNameTests extends munit.FunSuite:
  test("toID replaces all whitespace with dashes and lowercases everything"):
    val name = ListName("Hello   World")

    val expected = "hello-world"

    val result = ListName.toID(name)

    assertEquals(result, expected)

  test("toID doesn't change symbols"):
    val name = ListName("??!100")

    val expected = "??!100"

    val result = ListName.toID(name)

    assertEquals(result, expected)
