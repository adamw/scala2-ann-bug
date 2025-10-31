package macros

import scala.language.experimental.macros
import scala.reflect.macros.blackbox

object Macros {

  /** Macro that prints the annotations of each field in a case class during
    * compilation.
    *
    * Usage: printFieldAnnotations[MyCaseClass]
    *
    * @tparam T
    *   the case class type to inspect
    * @return
    *   Unit
    */
  def printFieldAnnotations[T]: Unit = macro printFieldAnnotationsImpl[T]

  def printFieldAnnotationsImpl[T: c.WeakTypeTag](
      c: blackbox.Context
  ): c.Expr[Unit] = {
    import c.universe._

    val tpe = weakTypeOf[T]

    c.info(
      c.enclosingPosition,
      s"Inspecting case class: ${tpe.typeSymbol.fullName}",
      force = true
    )

    // Get the primary constructor to access parameter annotations
    val primaryConstructor = tpe.decls.collectFirst {
      case m: MethodSymbol if m.isPrimaryConstructor => m
    }

    primaryConstructor match {
      case Some(ctor) =>
        val params = ctor.paramLists.flatten

        if (params.isEmpty) {
          c.warning(
            c.enclosingPosition,
            s"Type $tpe has no constructor parameters"
          )
        } else {
          params.foreach { param =>
            val paramName = param.name.toString
            val paramType = param.typeSignature
            val annotations = param.annotations

            c.info(
              c.enclosingPosition,
              s"Field: $paramName : $paramType",
              force = true
            )

            if (annotations.isEmpty) {
              c.info(c.enclosingPosition, s"  - No annotations", force = true)
            } else {
              annotations.foreach { annotation =>
                val annotationType = annotation.tree.tpe
                val annotationStr = show(annotation.tree)
                c.info(
                  c.enclosingPosition,
                  s"  - Annotation: $annotationType = $annotationStr",
                  force = true
                )
              }
            }
          }
        }
      case None =>
        c.warning(c.enclosingPosition, s"Type $tpe has no primary constructor")
    }

    // Return unit expression
    c.Expr[Unit](q"()")
  }
}
