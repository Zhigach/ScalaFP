package copy.validator

import cats.data.Validated
import java.io.File
import cats.data.NonEmptyList
import cats.data.ValidatedNel
import cats.data.Validated.Invalid
import cats.syntax.all._

object Validator:

  private def validateEquity(source: File, destination: File): ValidatedNel[String, (File, File)] =
    if source.getAbsolutePath =!= destination.getAbsolutePath then (source -> destination).validNel
    else "Destination must differ from the source".invalidNel

  private def validateReadable(file: File): ValidatedNel[String, File] =
    if file.canRead then file.validNel
    else "Source can't be open".invalidNel

  private def validateWritable(file: File): ValidatedNel[String, File] =
    if file.canWrite then file.validNel
    else "Destination must be writable".invalidNel

  def validateFiles(source: File, destination: File): ValidatedNel[String, (File, File)] =
    (validateEquity(source, destination), validateReadable(source), validateWritable(destination))
      .mapN((_, o, d) => o -> d)
