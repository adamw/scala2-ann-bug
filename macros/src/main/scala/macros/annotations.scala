package macros

import scala.annotation.StaticAnnotation

sealed trait InputAnnotation extends StaticAnnotation

class path extends InputAnnotation
class query(val name: String = "") extends InputAnnotation
class body(val s: String) extends InputAnnotation
class jsonbody extends body("x")
