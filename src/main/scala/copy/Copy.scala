import cats.syntax.all._
import cats.effect.Sync
import java.io._
import cats.effect.Resource

trait Copy:
  def copy[F[_]: Sync](origin: File, destination: File): F[Long]

object Copy:
  def impl[F[_]: Sync]: Copy = new Copy {
    
    override def copy[F[_]: Sync](origin: File, destination: File): F[Long] =
      inputOutputStreams(origin, destination).use { case (in, out) =>
        transfer(in, out, new Array[Byte](10* 1024), 0)
      }

    private def transfer[F[_]: Sync](
        origin: FileInputStream,
        destination: FileOutputStream,
        buffer: Array[Byte],
        acc: Long
    ): F[Long] =
      for {
        amount <- Sync[F].blocking(origin.read(buffer, 0, buffer.size))
        count  <-
          if (amount > -1)
            Sync[F].blocking(destination.write(buffer, 0, amount)) >>
             transfer(origin, destination, buffer, acc + amount)
          else Sync[F].pure(acc)
      } yield count

    private def inputStream[F[_]: Sync](file: File): Resource[F, FileInputStream] =
      Resource.make {
        Sync[F].blocking(new FileInputStream(file))
      } { inputStream =>
        Sync[F].blocking(inputStream.close()).handleErrorWith(t => Sync[F].unit)
      }

    private def outputStream[F[_]: Sync](file: File): Resource[F, FileOutputStream] =
      Resource.make {
        Sync[F].blocking(new FileOutputStream(file))
      } { outputStream =>
        Sync[F].blocking(outputStream.close()).handleErrorWith(t => Sync[F].unit)
      }

    private def inputOutputStreams[F[_]: Sync](in: File, out: File): Resource[F, (FileInputStream, FileOutputStream)] =
      for {
        in  <- inputStream(in)
        out <- outputStream(out)
      } yield (in, out)
  }
