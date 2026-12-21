import java.io.File
import cats.effect.IOApp
import cats.effect.ExitCode
import cats.effect.IO
import copy.validator.Validator
import cats.data.Validated._

object Main extends IOApp:
  private def validateArguments(orig: File, dest: File) = Validator
    .validateFiles(orig, dest)
    .fold(
      invalid =>
        IO.println(s"Following issues have been found: ${invalid.toList.mkString(", ")}") >>
          IO.raiseError(new IllegalArgumentException("Invalid arguments provided")),
      _ => IO.unit
    )
  override def run(args: List[String]): IO[ExitCode] =
    for {
      _ <- IO.raiseWhen(args.size < 2)(new IllegalArgumentException("Need two filenames"))
      (orig, dest) = (new File(args(0)), new File(args(1)))
      _     <- validateArguments(orig, dest)
      count <- Copy.impl[IO].copy(orig, dest)
      _     <- IO.println(s"$count bytes copied from ${orig.getPath} to ${dest.getPath}")
    } yield ExitCode.Success
