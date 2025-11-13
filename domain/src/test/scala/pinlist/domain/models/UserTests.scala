package pinlist.domain.models

class UserTests extends munit.FunSuite:
  test("toID does not change user name when no whitespace and lower"):
    val user = User("hello@test.net")

    val expected = "hello@test.net"

    val result = User.toID(user)

    assertEquals(result, expected)

  test("toID lowercases all"):
    val user = User("ABCD")

    val expected = "abcd"

    val result = User.toID(user)

    assertEquals(result, expected)

  test("toID removes any whitespace"):
    val user = User("a b c d   @ g m a i l . gov")

    val expected = "abcd@gmail.gov"

    val result = User.toID(user)

    assertEquals(result, expected)
