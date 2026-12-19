import java.io.File
import cats.effect.IOApp
import cats.effect.ExitCode
import cats.effect.IO

object Main extends IOApp:
  override def run(args: List[String]): IO[ExitCode] =
    for {
      _ <- IO.raiseWhen(args.size < 2)(new IllegalArgumentException("Need two filenames"))
      orig = new File(args(0))
      dest = new File(args(1))
      copy = Copy.impl[IO]
      count <- copy.copy[IO](orig, dest)
      _ <- IO.println(s"$count bytes copied from ${orig.getPath} to ${dest.getPath}")
    } yield ExitCode.Success
  