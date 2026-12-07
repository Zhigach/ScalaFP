import cats.effect.IO
import java.io.File
import cats.effect.kernel.Resource
import java.io.FileInputStream
import java.io.FileOutputStream

/**
  * copy with CE
  */
object Copy:

  private def inputStream(file: File): Resource[IO, FileInputStream] = 
    Resource.make{
      IO.blocking(new FileInputStream(file))
    } { inputStream => 
      IO.blocking(inputStream.close()).handleErrorWith(t => IO.unit)
    }
  
  private def outputStream(file: File): Resource[IO, FileOutputStream] = 
    Resource.make {
      IO.blocking(new FileOutputStream(file))
    } { outputStream => 
      IO.blocking(outputStream.close()).handleErrorWith(t => IO.unit)
    }

  private def inputOutputStreams(in: File, out: File): Resource[IO, (FileInputStream, FileOutputStream)] = 
    for { 
      in <- inputStream(in)
      out <- outputStream(out)
    } yield (in, out)

  private def transfer(in: FileInputStream, out: FileOutputStream, buffer: Array[Byte], acc: Long): IO[Long] = 
    for {
      amount <- IO.blocking(in.read(buffer, 0, buffer.size))
      count <- if (amount > -1) IO.blocking(out.write(buffer, 0, amount)) >> transfer(in, out, buffer, acc + amount)
      else IO.pure(acc)
    } yield count

  def copy(origin: File, destination: File): IO[Long] = 
    inputOutputStreams(origin, destination).use { case (in, out) => 
      transfer(in, out, new Array[Byte](1024 * 10), 0)
    }

