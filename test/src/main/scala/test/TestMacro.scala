package test

import macros._
import macros.Macros._

case class Product(
    @jsonbody id: String,
    @path name: String,
    @query("age") age: Int
)

object TestMacro {
  def main(args: Array[String]): Unit = {
    printFieldAnnotations[Product]
  }
}
