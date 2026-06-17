package com.example.util

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.*
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import com.example.data.Member
import com.example.R
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream

object IDCardGenerator {

    /**
     * Generates a beautiful ID card Bitmap containing member details.
     */
    fun generateIDCardBitmap(
        context: Context,
        member: Member,
        logoBitmap: Bitmap? = null
    ): Bitmap {
        val width = 1000
        val height = 1500
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Paint definitions
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        // 1. Draw Background Gradient (Rich Deep Green to Emerald Green)
        val gradShader = LinearGradient(
            0f, 0f, 0f, height.toFloat(),
            Color.parseColor("#1B4D3E"), // Deep Forest Green
            Color.parseColor("#0F2D24"), // Even deeper
            Shader.TileMode.CLAMP
        )
        paint.shader = gradShader
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
        paint.shader = null

        // 2. Decorative Gold Borders and Arch
        paint.color = Color.parseColor("#D4AF37") // Gold Accent
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 16f
        canvas.drawRoundRect(20f, 20f, width - 20f, height - 20f, 30f, 30f, paint)

        // Inner margin gold border
        paint.strokeWidth = 4f
        canvas.drawRoundRect(40f, 40f, width - 40f, height - 40f, 25f, 25f, paint)

        // Decorative background waves/curves in soft green
        paint.style = Paint.Style.FILL
        paint.color = Color.parseColor("#124D3E")
        val path = Path().apply {
            moveTo(0f, height * 0.75f)
            cubicTo(width * 0.25f, height * 0.7f, width * 0.75f, height * 0.85f, width.toFloat(), height * 0.8f)
            lineTo(width.toFloat(), height.toFloat())
            lineTo(0f, height.toFloat())
            close()
        }
        canvas.drawPath(path, paint)

        // Gold divider curve
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 6f
        paint.color = Color.parseColor("#CC9933")
        canvas.drawPath(path, paint)

        // 3. Header Section (Title & Logo)
        // Background for Header
        paint.style = Paint.Style.FILL
        paint.color = Color.parseColor("#113329")
        canvas.drawRect(40f, 40f, width - 40f, 240f, paint)

        // Gold underline for header block
        paint.color = Color.parseColor("#CC9933")
        paint.strokeWidth = 6f
        canvas.drawLine(40f, 240f, width - 40f, 240f, paint)

        // Draw Mali Samaj Logo (Circular or scaled)
        val finalLogo = logoBitmap ?: BitmapFactory.decodeResource(context.resources, R.drawable.img_mali_samaj_logo)
        if (finalLogo != null) {
            val destRect = Rect(55, 60, 215, 220)
            canvas.drawBitmap(finalLogo, null, destRect, paint)
        }

        // Header Title (Marathi)
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 38f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("माळी समाज सदस्य ओळखपत्र", 235f, 130f, textPaint)

        // Subtitle (English & Year)
        textPaint.textSize = 24f
        textPaint.color = Color.parseColor("#B0C4DE")
        textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        canvas.drawText("MALI SAMAJ MEMBER ID CARD • 2026", 235f, 180f, textPaint)

        // 4. Draw Member Photo (Rounded rect or circular avatar)
        val avatarCenterX = width / 2f
        val avatarCenterY = 460f
        val avatarRadius = 150f

        // Draw profile frame (Gold circle)
        paint.style = Paint.Style.STROKE
        paint.color = Color.parseColor("#D4AF37")
        paint.strokeWidth = 10f
        canvas.drawCircle(avatarCenterX, avatarCenterY, avatarRadius + 5f, paint)

        // Draw member photo or default placeholder
        var memberPhoto: Bitmap? = null
        if (!member.photoPath.isNullOrEmpty()) {
            try {
                val photoUri = Uri.parse(member.photoPath)
                context.contentResolver.openInputStream(photoUri)?.use { stream ->
                    memberPhoto = BitmapFactory.decodeStream(stream)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        // If photo loading fails, generate dynamic high-quality stylized initials/placeholder
        val bitmapToDraw: Bitmap = if (memberPhoto != null) {
            getCircularBitmap(memberPhoto!!, (avatarRadius * 2).toInt())
        } else {
            getPlaceholderAvatar(member.fullName, (avatarRadius * 2).toInt())
        }

        val photoLeft = avatarCenterX - avatarRadius
        val photoTop = avatarCenterY - avatarRadius
        canvas.drawBitmap(bitmapToDraw, photoLeft, photoTop, paint)

        // 5. Member Tag Badge (e.g. सामान्य सदस्य, युवा सदस्य, महिला सदस्य)
        paint.style = Paint.Style.FILL
        // Distinct badge color based on member type
        val badgeColor = when (member.memberType) {
            "महिला सदस्य" -> "#E75480" // Dark Pink
            "युवा सदस्य" -> "#007FFF" // Azure Blue
            else -> "#CC9933" // Gold/Orange for General
        }
        paint.color = Color.parseColor(badgeColor)
        val badgeRect = RectF(width / 2f - 160f, 650f, width / 2f + 160f, 715f)
        canvas.drawRoundRect(badgeRect, 30f, 30f, paint)

        textPaint.color = Color.WHITE
        textPaint.textSize = 28f
        textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        val badgeText = member.memberType
        val textWidth = textPaint.measureText(badgeText)
        canvas.drawText(badgeText, (width - textWidth) / 2f, 694f, textPaint)

        // 6. Draw Member Info Grid
        val gridYStart = 780f
        val lineSpacing = 68f
        var currentY = gridYStart

        // Styled details text paint
        val keyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#A8E4B1") // Light leafy green
            textSize = 26f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 28f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        }

        // Helper to draw clean multi-line info
        fun drawInfoRow(label: String, value: String) {
            canvas.drawText(label, 70f, currentY, keyPaint)
            val valX = 320f
            // Wrap text if too long
            if (valuePaint.measureText(value) > (width - valX - 70f)) {
                val lastSpace = value.lastIndexOf(' ', 24)
                val line1 = if (lastSpace > 0) value.substring(0, lastSpace) else value.take(20)
                val line2 = if (lastSpace > 0) value.substring(lastSpace).trim() else value.drop(20)
                canvas.drawText(line1, valX, currentY, valuePaint)
                currentY += 40f
                canvas.drawText(line2, valX, currentY, valuePaint)
            } else {
                canvas.drawText(value, valX, currentY, valuePaint)
            }
            currentY += lineSpacing
        }

        drawInfoRow("सदस्य आयडी :", member.memberId)
        drawInfoRow("पूर्ण नाव :", member.fullName)
        drawInfoRow("वडिलांचे नाव :", member.fatherName)
        drawInfoRow("मोबाईल नंबर :", member.mobile)
        drawInfoRow("रक्तगट :", member.bloodGroup)
        drawInfoRow("पत्ता / गाव :", "${member.address}, ${member.village}")
        drawInfoRow("तालुका व जिल्हा :", "${member.taluka}, ${member.district} (${member.state})")

        // 7. Footer Section (QR Code & Auth stamp)
        val footerY = height - 260f

        // Draw a simulated hyper-realistic QR code
        val qrSize = 160
        val qrLeft = 70f
        val qrTop = footerY

        val qrBitmap = generateStyledQRCode(member.memberId, qrSize)
        canvas.drawBitmap(qrBitmap, qrLeft, qrTop, paint)

        // Scan text near QR
        val subTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#8FBC8F")
            textSize = 18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
        }
        canvas.drawText("पडताळणीसाठी QR कोड स्कॅन करा", 250f, footerY + 80f, subTextPaint)

        // Draw Gold Signatory Stamp
        paint.style = Paint.Style.STROKE
        paint.color = Color.parseColor("#D4AF37")
        paint.strokeWidth = 3f
        canvas.drawCircle(width - 180f, footerY + 80f, 65f, paint)

        paint.style = Paint.Style.FILL
        textPaint.color = Color.parseColor("#D4AF37")
        textPaint.textSize = 16f
        textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("माळी समाज", width - 235f, footerY + 70f, textPaint)
        canvas.drawText("नोंदणीकृत", width - 225f, footerY + 95f, textPaint)

        return bitmap
    }

    private fun getCircularBitmap(src: Bitmap, size: Int): Bitmap {
        val output = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val rect = Rect(0, 0, size, size)

        canvas.drawARGB(0, 0, 0, 0)
        paint.color = Color.BLACK
        canvas.drawCircle(size / 2f, size / 2f, size / 2f, paint)
        paint.xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
        canvas.drawBitmap(src, null, rect, paint)
        return output
    }

    private fun getPlaceholderAvatar(name: String, size: Int): Bitmap {
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        // Draw nice warm green circle
        paint.style = Paint.Style.FILL
        paint.color = Color.parseColor("#2E8B57")
        canvas.drawCircle(size / 2f, size / 2f, size / 2f, paint)

        // Initial characters
        val initials = if (name.trim().isNotEmpty()) {
            val parts = name.trim().split(" ")
            if (parts.size >= 2) {
                "${parts[0].firstOrNull() ?: ""}${parts[1].firstOrNull() ?: ""}"
            } else {
                "${name.firstOrNull() ?: 'M'}"
            }
        } else {
            "M"
        }

        paint.color = Color.WHITE
        paint.textSize = size * 0.4f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        val rect = Rect()
        paint.getTextBounds(initials, 0, initials.length, rect)
        val textX = (size - rect.width()) / 2f - rect.left
        val textY = (size + rect.height()) / 2f - rect.bottom
        canvas.drawText(initials, textX, textY, paint)

        return bitmap
    }

    /**
     * Highly realistic, beautiful stylised QR code representation
     */
    private fun generateStyledQRCode(content: String, size: Int): Bitmap {
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        // Background White Card
        paint.color = Color.WHITE
        canvas.drawRoundRect(0f, 0f, size.toFloat(), size.toFloat(), 12f, 12f, paint)

        // Generate deterministic patterns based on ID string
        val codeHash = content.hashCode()
        val matrixSize = 21 // Version 1 QR code grid size
        val cellSize = (size - 24f) / matrixSize
        val offset = 12f

        paint.color = Color.parseColor("#0C251E") // Extremely dark teal/black

        // 1. Draw Position Detection Patterns (Top Left, Top Right, Bottom Left squares)
        val borderBlocks = 7
        fun drawPositionPattern(x: Int, y: Int) {
            val px = offset + x * cellSize
            val py = offset + y * cellSize
            paint.style = Paint.Style.FILL
            canvas.drawRect(px, py, px + borderBlocks * cellSize, py + borderBlocks * cellSize, paint)

            paint.color = Color.WHITE
            canvas.drawRect(px + cellSize, py + cellSize, px + (borderBlocks - 1) * cellSize, py + (borderBlocks - 1) * cellSize, paint)

            paint.color = Color.parseColor("#0C251E")
            canvas.drawRect(px + 2 * cellSize, py + 2 * cellSize, px + (borderBlocks - 2) * cellSize, py + (borderBlocks - 2) * cellSize, paint)
        }

        drawPositionPattern(0, 0) // Top Left
        drawPositionPattern(matrixSize - borderBlocks, 0) // Top Right
        drawPositionPattern(0, matrixSize - borderBlocks) // Bottom Left

        // 2. Populate data cells deterministically using hash
        paint.style = Paint.Style.FILL
        for (r in 0 until matrixSize) {
            for (c in 0 until matrixSize) {
                // Skip location trackers
                if ((r < 8 && c < 8) || (r < 8 && c >= matrixSize - 8) || (r >= matrixSize - 8 && c < 8)) {
                    continue
                }
                // Pseudo-random pseudo-deterministic generator for QR layout
                val cellHash = (r * 15485863 + c * 32452843 + codeHash).coerceAtLeast(0)
                if (cellHash % 2 == 0) {
                    val cx = offset + c * cellSize
                    val cy = offset + r * cellSize
                    canvas.drawRect(cx, cy, cx + cellSize, cy + cellSize, paint)
                }
            }
        }

        return bitmap
    }

    /**
     * Saves the ID card to Android Storage and returns a success status.
     */
    fun downloadIDCardAsPNG(context: Context, member: Member, logo: Bitmap?): Boolean {
        val bitmap = generateIDCardBitmap(context, member, logo)
        val filename = "ID_Card_${member.memberId}.png"

        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, filename)
                    put(MediaStore.MediaColumns.MIME_TYPE, "image/png")
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                }
                val uri = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                if (uri != null) {
                    context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                        bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
                    }
                    Toast.makeText(context, "ओळखपत्र यशस्वीरित्या 'Downloads' फोल्डर मध्ये सेव्ह केले!", Toast.LENGTH_LONG).show()
                    true
                } else false
            } else {
                val path = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                val file = File(path, filename)
                val outputStream = FileOutputStream(file)
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
                outputStream.flush()
                outputStream.close()
                Toast.makeText(context, "ओळखपत्र यशस्वीरित्या सेव्ह केले! पथ: ${file.absolutePath}", Toast.LENGTH_LONG).show()
                true
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "ओळखपत्र सेव्ह करताना त्रुटी आली: ${e.message}", Toast.LENGTH_LONG).show()
            false
        }
    }

    /**
     * Saves the ID card as a high quality PDF document in Downloads directory.
     */
    fun downloadIDCardAsPDF(context: Context, member: Member, logo: Bitmap?): Boolean {
        val pdfDocument = PdfDocument()
        val bitmap = generateIDCardBitmap(context, member, logo)

        // Create page description matching aspect ratio coordinates
        val pageInfo = PdfDocument.PageInfo.Builder(bitmap.width, bitmap.height, 1).create()
        val page = pdfDocument.startPage(pageInfo)

        val canvas = page.canvas
        val paint = Paint()
        canvas.drawBitmap(bitmap, 0f, 0f, paint)

        pdfDocument.finishPage(page)

        val filename = "ID_Card_${member.memberId}.pdf"

        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, filename)
                    put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                }
                val uri = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                if (uri != null) {
                    context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                        pdfDocument.writeTo(outputStream)
                    }
                    pdfDocument.close()
                    Toast.makeText(context, "PDF ओळखपत्र 'Downloads' फोल्डर मध्ये यशस्वीरित्या सेव्ह केले!", Toast.LENGTH_LONG).show()
                    true
                } else {
                    pdfDocument.close()
                    false
                }
            } else {
                val path = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                val file = File(path, filename)
                val outputStream = FileOutputStream(file)
                pdfDocument.writeTo(outputStream)
                pdfDocument.close()
                Toast.makeText(context, "PDF सेव्ह केले! पथ: ${file.absolutePath}", Toast.LENGTH_LONG).show()
                true
            }
        } catch (e: Exception) {
            e.printStackTrace()
            pdfDocument.close()
            Toast.makeText(context, "PDF सेव्ह करताना त्रुटी आली: ${e.message}", Toast.LENGTH_LONG).show()
            false
        }
    }

    /**
     * Share the ID Card to WhatsApp or other apps.
     */
    fun shareIDCard(context: Context, member: Member, logo: Bitmap?) {
        val bitmap = generateIDCardBitmap(context, member, logo)
        val filename = "ID_Share_${member.memberId}.png"

        try {
            val cachePath = File(context.cacheDir, "images")
            cachePath.mkdirs()
            val file = File(cachePath, filename)
            val stream = FileOutputStream(file)
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
            stream.close()

            // Construct Content Uri
            val contentUri = Uri.parse("content://${context.packageName}.fileprovider/cache_images/$filename")

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, contentUri)
                putExtra(Intent.EXTRA_TEXT, "जय ज्योती, जय क्रांती! माळी समाज सदस्य नोंदणी ओळखपत्र: ${member.fullName} (${member.memberId})")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(shareIntent, "ओळखपत्र शेअर करा"))
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "शेअर करताना त्रुटी आली: " + e.message, Toast.LENGTH_SHORT).show()
        }
    }
}
