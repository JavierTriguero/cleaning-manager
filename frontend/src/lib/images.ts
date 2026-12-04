/**
 * Reduce una foto del movil antes de subirla. Una foto de camara pesa 3-8 MB y mide 4000 px;
 * para ver una puerta rota basta con 1600 px en JPEG, que se queda en unos 200-400 KB y se
 * sube rapido aunque haya poca cobertura.
 *
 * `imageOrientation: 'from-image'` respeta la orientacion EXIF: sin eso, las fotos hechas en
 * vertical salen giradas.
 */
const MAX_LADO = 1600
const CALIDAD = 0.8

export async function reducirFoto(file: File): Promise<Blob> {
  const bitmap = await createImageBitmap(file, { imageOrientation: 'from-image' })
  const escala = Math.min(1, MAX_LADO / Math.max(bitmap.width, bitmap.height))
  const ancho = Math.round(bitmap.width * escala)
  const alto = Math.round(bitmap.height * escala)

  const canvas = document.createElement('canvas')
  canvas.width = ancho
  canvas.height = alto
  const ctx = canvas.getContext('2d')
  if (ctx === null) {
    throw new Error('El navegador no permite procesar la imagen')
  }
  ctx.drawImage(bitmap, 0, 0, ancho, alto)
  bitmap.close()

  return new Promise((resolve, reject) => {
    canvas.toBlob(
      (blob) => (blob ? resolve(blob) : reject(new Error('No se ha podido convertir la foto'))),
      'image/jpeg',
      CALIDAD,
    )
  })
}
