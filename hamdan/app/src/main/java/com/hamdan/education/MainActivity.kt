// Hamdan build trigger: rebuild current Aden textbook catalog.
package com.hamdan.education

import android.os.Bundle
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.app.DownloadManager
import android.os.Environment
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.Image
import kotlinx.coroutines.delay
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Navy = Color(0xFF064E3B)
private val Blue = Color(0xFF047857)
private val Sky = Color(0xFFECFDF5)
private val Ink = Color(0xFF172033)
private val Muted = Color(0xFF64748B)

private data class VerifiedBook(
    val title: String,
    val grade: String,
    val subject: String,
    val pages: Int,
    val sourceUrl: String,
    val edition: String = ""
)
private fun enqueueBookDownload(context: Context, book: VerifiedBook): Long {
    val fileName = (book.grade + "_" + book.title)
        .replace(Regex("[^\\p{L}\\p{N} -]"), "")
        .replace(" ", "_") + ".pdf"
    val request = DownloadManager.Request(Uri.parse(book.sourceUrl))
        .setTitle(book.title)
        .setDescription("تنزيل كتاب همدان علي لقراءته دون إنترنت")
        .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
        .setDestinationInExternalFilesDir(context, Environment.DIRECTORY_DOWNLOADS, fileName)
    return context.getSystemService(DownloadManager::class.java).enqueue(request)
}

private val verifiedAdenBooks = listOf(
    VerifiedBook("أقرأ وأتعلم – الجزء الأول", "الأول الأساسي", "اللغة العربية", 0, "https://drive.google.com/uc?export=download&id=1thXlqIqKlsG70M4ecu_Zficss4zW-IGr", "طبعة 2017"),
    VerifiedBook("أقرأ وأتعلم – الجزء الثاني", "الأول الأساسي", "اللغة العربية", 0, "https://drive.google.com/uc?export=download&id=1rr8vKSSKZZJWJIOh9hv3eMcak2NQfyNK", "طبعة 2017"),
    VerifiedBook("القراءة – الجزء الأول", "الأول الأساسي", "اللغة العربية", 0, "https://drive.google.com/uc?export=download&id=1od7wpXoDzFQ5-VwTKUDzCpTNQBFPLVlf", "طبعة 2014"),
    VerifiedBook("القراءة – الجزء الثاني", "الأول الأساسي", "اللغة العربية", 0, "https://drive.google.com/uc?export=download&id=16z-74E2M9kUwaI_V9qowuSLs4lHh3km5", "طبعة 2017"),
    VerifiedBook("القرآن الكريم وعلومه والتربية الإسلامية – الجزء الأول", "الأول الأساسي", "التربية الإسلامية", 0, "https://drive.google.com/uc?export=download&id=1Wgm8fDxTUP1-Cdcf1HOalzohnnKOj3N7", "طبعة 2015"),
    VerifiedBook("القرآن الكريم وعلومه والتربية الإسلامية – الجزء الثاني", "الأول الأساسي", "التربية الإسلامية", 0, "https://drive.google.com/uc?export=download&id=1RApxkfYy7FTZWXz555iaJhnDU8xpIV5C", "طبعة 2017"),
    VerifiedBook("الرياضيات – الجزء الأول", "الأول الأساسي", "الرياضيات", 0, "https://drive.google.com/uc?export=download&id=1cmA7NAiVltJXL9gidd9bbBw4r4H74Ru1", "طبعة 2015"),
    VerifiedBook("الرياضيات – الجزء الثاني", "الأول الأساسي", "الرياضيات", 0, "https://drive.google.com/uc?export=download&id=1bdGmq48CHIjNOecgzdVGcv5HBwAaN4bq", "طبعة 2017"),
    VerifiedBook("العلوم – الجزء الأول", "الأول الأساسي", "العلوم", 0, "https://drive.google.com/uc?export=download&id=1ji_3Ih_Bkc-DwcttDfDqkzoG-2TrCB3i", "طبعة 2017"),
    VerifiedBook("العلوم – الجزء الثاني", "الأول الأساسي", "العلوم", 0, "https://drive.google.com/uc?export=download&id=1EsZYUrgTjpXkDo6PU3nGCOpHz3jz1ghv", "طبعة 2017"),
    VerifiedBook("القراءة – الجزء الأول", "الثاني الأساسي", "اللغة العربية", 0, "https://drive.google.com/uc?export=download&id=1t6DkMlTdjKJsGcVmuzHr8KSNPiYHQE-W", "طبعة 2017"),
    VerifiedBook("القراءة – الجزء الثاني", "الثاني الأساسي", "اللغة العربية", 0, "https://drive.google.com/uc?export=download&id=11PHO-qV7tQ0e3FNvASo_vFnQn-Xt-UDY", "طبعة 2017"),
    VerifiedBook("القرآن الكريم وعلومه والتربية الإسلامية – الجزء الأول", "الثاني الأساسي", "التربية الإسلامية", 0, "https://drive.google.com/uc?export=download&id=1mxS6AjeI60B--INSYYF9mRVFbZNzPSjF", "طبعة 2017"),
    VerifiedBook("القرآن الكريم وعلومه والتربية الإسلامية – الجزء الثاني", "الثاني الأساسي", "التربية الإسلامية", 0, "https://drive.google.com/uc?export=download&id=1ZiRWxaYXVAW5NHyCjJQw-alMwv-eEG2r", "طبعة 2017"),
    VerifiedBook("الرياضيات – الجزء الأول", "الثاني الأساسي", "الرياضيات", 0, "https://drive.google.com/uc?export=download&id=1CSuTd0T_BbC4iVBfjD_EZFGqjc0Q05nO", "طبعة 2017"),
    VerifiedBook("الرياضيات – الجزء الثاني", "الثاني الأساسي", "الرياضيات", 0, "https://drive.google.com/uc?export=download&id=1psi1ZxLL9ljIaYubvPz4KImNl-aiVNcT", "طبعة 2017"),
    VerifiedBook("العلوم", "الثاني الأساسي", "العلوم", 0, "https://drive.google.com/uc?export=download&id=1H0Kq5RNZg1UOh4u47ucKALYVAJCiLyjx", "طبعة 2014"),
    VerifiedBook("القراءة – الجزء الأول", "الثالث الأساسي", "اللغة العربية", 0, "https://drive.google.com/uc?export=download&id=1BriwLcC00VxAkSQKvEs8aeVl2vH-ePi3", "طبعة 2017"),
    VerifiedBook("القراءة – الجزء الثاني", "الثالث الأساسي", "اللغة العربية", 0, "https://drive.google.com/uc?export=download&id=1KqQSo1vkgR6GRYMMo3wypP6nTEyWwtrO", "طبعة 2017"),
    VerifiedBook("القرآن الكريم وعلومه والتربية الإسلامية – الجزء الأول", "الثالث الأساسي", "التربية الإسلامية", 0, "https://drive.google.com/uc?export=download&id=1SwHFSFbnr9piZdde7F1X4MAYCyE45egc", "طبعة 2017"),
    VerifiedBook("القرآن الكريم وعلومه والتربية الإسلامية – الجزء الثاني", "الثالث الأساسي", "التربية الإسلامية", 0, "https://drive.google.com/uc?export=download&id=1Og1XAM31DteUmRb1UQjIMb3YJ5AEZ8ce", "طبعة 2017"),
    VerifiedBook("الرياضيات – الجزء الأول", "الثالث الأساسي", "الرياضيات", 0, "https://drive.google.com/uc?export=download&id=1oeLWnWM4URwVfQ7vlW3t-PoyCzxJRF9_", "طبعة 2017"),
    VerifiedBook("الرياضيات – الجزء الثاني", "الثالث الأساسي", "الرياضيات", 0, "https://drive.google.com/uc?export=download&id=1qzIzlZNBt6TgVkcnwMacrxsznbVGR94I", "طبعة 2017"),
    VerifiedBook("العلوم", "الثالث الأساسي", "العلوم", 0, "https://drive.google.com/uc?export=download&id=1WSDhKJBM3bNW1Kk_O2J4EuHcAfBC90XC", "طبعة 2017"),
    VerifiedBook("التربية الاجتماعية", "الثالث الأساسي", "التربية الاجتماعية", 0, "https://drive.google.com/uc?export=download&id=1ayBjz7u_dzx4xFT3DiQaRmkKUxDzI1rr", "طبعة 2017"),
    VerifiedBook("لغتي العربية – الجزء الأول", "الرابع الأساسي", "اللغة العربية", 0, "https://drive.google.com/uc?export=download&id=1Kuk80nsjQnLTVBwECEGWYm4jealCM58E", "طبعة 2017"),
    VerifiedBook("لغتي العربية – الجزء الثاني", "الرابع الأساسي", "اللغة العربية", 0, "https://drive.google.com/uc?export=download&id=1MEd6MftfbEBDhOQ8xjK-5P0QvPPwe9k9", "طبعة 2017"),
    VerifiedBook("القرآن الكريم وعلومه", "الرابع الأساسي", "القرآن الكريم", 0, "https://drive.google.com/uc?export=download&id=12SinT2CJRkHbLoRIrSXgtOxhkOCzm3IV", "طبعة 2018"),
    VerifiedBook("التربية الإسلامية", "الرابع الأساسي", "التربية الإسلامية", 0, "https://drive.google.com/uc?export=download&id=1kqaMk5Bsaw5L3UKDNH4kXGNprfHQI74t", "طبعة 2017"),
    VerifiedBook("الرياضيات – الجزء الأول", "الرابع الأساسي", "الرياضيات", 0, "https://drive.google.com/uc?export=download&id=1HmvuAo285oZmETdxx1DLLarYGBlofQ48", "طبعة 2017"),
    VerifiedBook("الرياضيات – الجزء الثاني", "الرابع الأساسي", "الرياضيات", 0, "https://drive.google.com/uc?export=download&id=1RDCv3crBXDDMS7dKsbvt8PfRdN-2MuAn", "طبعة 2017"),
    VerifiedBook("العلوم – الجزء الأول", "الرابع الأساسي", "العلوم", 0, "https://drive.google.com/uc?export=download&id=1NgZ5HlGJBokWHGgLGbYtEXMMLLmhTmzl", "طبعة 2017"),
    VerifiedBook("العلوم – الجزء الثاني", "الرابع الأساسي", "العلوم", 0, "https://drive.google.com/uc?export=download&id=1uGujxlVhamhKxjBKWoaGsbFONgu36nYh", "طبعة 2017"),
    VerifiedBook("التربية الاجتماعية", "الرابع الأساسي", "التربية الاجتماعية", 0, "https://drive.google.com/uc?export=download&id=1lAOQrFwbbCG33cERbSGNclCr1d0Gfs7u", "طبعة 2017"),
    VerifiedBook("لغتي العربية – الجزء الأول", "الخامس الأساسي", "اللغة العربية", 0, "https://drive.google.com/uc?export=download&id=1YzOJenq8AJlXLC76KihxzfPZEt4Q6xub", "طبعة 2014"),
    VerifiedBook("لغتي العربية – الجزء الثاني", "الخامس الأساسي", "اللغة العربية", 0, "https://drive.google.com/uc?export=download&id=1sspT6oLBdk3RLsNXcOEvrpS0ab7vy6Nx", "طبعة 2014"),
    VerifiedBook("القرآن الكريم", "الخامس الأساسي", "القرآن الكريم", 0, "https://drive.google.com/uc?export=download&id=1CeC4Ot3CVw7wmkaYP4hLFSFKN4jD_6HM", "طبعة 2017"),
    VerifiedBook("التربية الإسلامية", "الخامس الأساسي", "التربية الإسلامية", 0, "https://drive.google.com/uc?export=download&id=1IxkMxPQ2yJMBS7Ac-iCqLwje8x3qgJAB", "طبعة 2017"),
    VerifiedBook("الرياضيات – الجزء الأول", "الخامس الأساسي", "الرياضيات", 0, "https://drive.google.com/uc?export=download&id=1fXoGyF9biMiQANQ92MQ-gYAVPCMwykwk", "طبعة 2017"),
    VerifiedBook("الرياضيات – الجزء الثاني", "الخامس الأساسي", "الرياضيات", 0, "https://drive.google.com/uc?export=download&id=1_oYUh7zHl6U_s6lxgminjeG2AcMs0bLe", "طبعة 2017"),
    VerifiedBook("العلوم – الجزء الأول", "الخامس الأساسي", "العلوم", 0, "https://drive.google.com/uc?export=download&id=1ed4j4EEy2Nr6elLJbY4WNck2ll9q_gTe", "طبعة 2017"),
    VerifiedBook("العلوم – الجزء الثاني", "الخامس الأساسي", "العلوم", 0, "https://drive.google.com/uc?export=download&id=14pGb_CnmNJHreZNdj0cgXZ2V9337sa1N", "طبعة 2017"),
    VerifiedBook("التاريخ", "الخامس الأساسي", "التاريخ", 0, "https://drive.google.com/uc?export=download&id=1DWextERKtGqeOVfI5In4ZCVLwSqYbIli", "طبعة 2017"),
    VerifiedBook("الجغرافيا", "الخامس الأساسي", "الجغرافيا", 0, "https://drive.google.com/uc?export=download&id=1gZhmS2b2BUuhHB97MEXqSuJPXkLZfCEk", "طبعة 2017"),
    VerifiedBook("التربية الوطنية", "الخامس الأساسي", "التربية الوطنية", 0, "https://drive.google.com/uc?export=download&id=1gOPomfFaV-J43Ms6nxjySaHpTjPHSs0L", "طبعة 2017"),
    VerifiedBook("القراءة – الجزء الأول", "الأول الثانوي", "اللغة العربية", 0, "https://drive.google.com/uc?export=download&id=12T8nrkLzfEU9ZjxAD9hNY_4c_wDA3qqc", "طبعة 2017"),
    VerifiedBook("القراءة – الجزء الثاني", "الأول الثانوي", "اللغة العربية", 0, "https://drive.google.com/uc?export=download&id=1d0BKRN1dB90kfcopwKmjXSA3ij7GEZ7a", "طبعة 2017"),
    VerifiedBook("النحو والصرف – الجزء الأول", "الأول الثانوي", "اللغة العربية", 0, "https://drive.google.com/uc?export=download&id=1gds-YoE_PMv_IHvnOYoJJJJm4Nb_h1CO", "طبعة 2017"),
    VerifiedBook("النحو والصرف – الجزء الثاني", "الأول الثانوي", "اللغة العربية", 0, "https://drive.google.com/uc?export=download&id=1Ci3onoOfJ6NN0QS1vbhty6XmNwnzkYpz", "طبعة 2017"),
    VerifiedBook("الأدب والنصوص والبلاغة – الجزء الأول", "الأول الثانوي", "اللغة العربية", 0, "https://drive.google.com/uc?export=download&id=18VX0UYtonDOsgqxyA1kMHkGyDu-HjTb-", "طبعة 2018"),
    VerifiedBook("الأدب والنصوص والبلاغة – الجزء الثاني", "الأول الثانوي", "اللغة العربية", 0, "https://drive.google.com/uc?export=download&id=1OBsfX5rAKYNjSWp7pNPfR4LPqfD1wYVa", "طبعة 2017"),
    VerifiedBook("القرآن الكريم وعلومه", "الأول الثانوي", "القرآن الكريم", 0, "https://drive.google.com/uc?export=download&id=1rgha8039xK4Rs-83LRM-HDDxqzngyekV", "طبعة 2017"),
    VerifiedBook("الإيمان", "الأول الثانوي", "التربية الإسلامية", 0, "https://drive.google.com/uc?export=download&id=10bHT_TTSe2uEdWrR7R0a9MO4m_5byKRa", "طبعة 2017"),
    VerifiedBook("الفقه والحديث", "الأول الثانوي", "التربية الإسلامية", 0, "https://drive.google.com/uc?export=download&id=17qWA6mjFNL1vVMgRWpj45bKbyuSvlSG9", "طبعة 2018"),
    VerifiedBook("السيرة النبوية", "الأول الثانوي", "التربية الإسلامية", 0, "https://drive.google.com/uc?export=download&id=1id6wfVQWWdNEhPmjetZ1LRLtJ97ONWyC", "طبعة 2017"),
    VerifiedBook("اللغة الإنجليزية – كتاب التمارين", "الأول الثانوي", "اللغة الإنجليزية", 0, "https://drive.google.com/uc?export=download&id=1rvJ-Dal-fFb-uqTehLobxGo6_03cwjCY", "كتاب تمارين"),
    VerifiedBook("اللغة الإنجليزية – كتاب الدروس", "الأول الثانوي", "اللغة الإنجليزية", 0, "https://drive.google.com/uc?export=download&id=149mKFPhbtmFmezzv_-HaR1Opfc1XkBNF", "كتاب دروس"),
    VerifiedBook("الرياضيات – التمارين", "الأول الثانوي", "الرياضيات", 0, "https://drive.google.com/uc?export=download&id=1Hg0tKsYFQYxbx44_QgPDeJoxyEm9r54t", "طبعة 2017"),
    VerifiedBook("الرياضيات – الجزء الأول", "الأول الثانوي", "الرياضيات", 0, "https://drive.google.com/uc?export=download&id=1aSVemrsNjMxo5xejfUqfo1Rr7BObRIxC", "طبعة 2017"),
    VerifiedBook("الرياضيات – الجزء الثاني", "الأول الثانوي", "الرياضيات", 0, "https://drive.google.com/uc?export=download&id=1EXKGudJaKn5hORScPDOSC7juJ01Zh55L", "طبعة 2017"),
    VerifiedBook("الفيزياء", "الأول الثانوي", "الفيزياء", 0, "https://drive.google.com/uc?export=download&id=1C4t0TB-EFmfFqF8WbXOqMfkN4w-Ua3MO", "طبعة 2017"),
    VerifiedBook("الفيزياء – الأنشطة والتجارب العلمية", "الأول الثانوي", "الفيزياء", 0, "https://drive.google.com/uc?export=download&id=1NyGEGRJcFATjAX2MTmu2fIBSH7YjDb9o", "طبعة 2017"),
    VerifiedBook("الكيمياء", "الأول الثانوي", "الكيمياء", 0, "https://drive.google.com/uc?export=download&id=1NPjKxdwWZ2xd7CBvA2C_VJcmfWl8i2Be", "طبعة 2017"),
    VerifiedBook("الكيمياء – الأنشطة والتجارب العلمية", "الأول الثانوي", "الكيمياء", 0, "https://drive.google.com/uc?export=download&id=1g-B9tiQn8n6hEB8WzZEpRsjx_Tug5-fh", "طبعة 2017"),
    VerifiedBook("الأحياء", "الأول الثانوي", "الأحياء", 0, "https://drive.google.com/uc?export=download&id=1yxWc4UFKfVUtf7QLRxVYyELYy6zlPVjI", "طبعة 2017"),
    VerifiedBook("الأحياء – الأنشطة والتجارب العلمية", "الأول الثانوي", "الأحياء", 0, "https://drive.google.com/uc?export=download&id=1e7mWhXDomsQGgx-Aa3o9gvdiV5S9ESlT", "طبعة 2017"),
    VerifiedBook("التاريخ – الجزء الأول", "الأول الثانوي", "التاريخ", 0, "https://drive.google.com/uc?export=download&id=1_7cXowLvjo4Xk9dRWaiCaJZRto6Vk9k8", "طبعة 2017"),
    VerifiedBook("التاريخ – الجزء الثاني", "الأول الثانوي", "التاريخ", 0, "https://drive.google.com/uc?export=download&id=1CWGE_sYxKsxu9E7wnTBCG1O2GZ5dZXc9", "طبعة 2017"),
    VerifiedBook("الجغرافيا", "الأول الثانوي", "الجغرافيا", 0, "https://drive.google.com/uc?export=download&id=17iPojn7JE9uiLPaSfXR15O8lT-o3j9ye", "طبعة 2014"),
    VerifiedBook("المجتمع اليمني", "الأول الثانوي", "المجتمع اليمني", 0, "https://drive.google.com/uc?export=download&id=1gW4xTcw94SDvjCSx8QuTrrNDW8wUJpIe", "طبعة 2017"),
    VerifiedBook("الحاسوب", "الأول الثانوي", "الحاسوب", 0, "https://drive.google.com/uc?export=download&id=1l7_dvm7z7Ir5E0Skm7ThXM6HvYYt1BgV", "طبعة 2017"),
    VerifiedBook("لغتي العربية – الجزء الأول", "السادس الأساسي", "اللغة العربية", 0, "https://drive.google.com/uc?export=download&id=1ZDvzLlXpyQlkGfM5uPUZbY25PJBFVMOr", "طبعة 2017"),
    VerifiedBook("لغتي العربية – الجزء الثاني", "السادس الأساسي", "اللغة العربية", 0, "https://drive.google.com/uc?export=download&id=1iNPTICJI3yZVtaePQJHoSfZX5iRsxnTb", "طبعة 2017"),
    VerifiedBook("القرآن الكريم وعلومه", "السادس الأساسي", "القرآن الكريم", 0, "https://drive.google.com/uc?export=download&id=1Jlz-ZJgdjq_LF-fvM0EFhXarWznIdeSy", "طبعة 2017"),
    VerifiedBook("التربية الإسلامية", "السادس الأساسي", "التربية الإسلامية", 0, "https://drive.google.com/uc?export=download&id=1R5ffpS_b3AQqccetqPPhKwAPLD7RXRvN", "طبعة 2017"),
    VerifiedBook("الرياضيات – الجزء الأول", "السادس الأساسي", "الرياضيات", 0, "https://drive.google.com/uc?export=download&id=1itVI1f24sG9thH1RGv_r5UHPi1k-wOz4", "طبعة 2014"),
    VerifiedBook("الرياضيات – الجزء الثاني", "السادس الأساسي", "الرياضيات", 0, "https://drive.google.com/uc?export=download&id=1PUeLEqQux2o7qyuTJyqt5G2Kp8to_-CU", "طبعة 2017"),
    VerifiedBook("العلوم – الجزء الأول", "السادس الأساسي", "العلوم", 0, "https://drive.google.com/uc?export=download&id=1zmwivFsXmnFkbOivxk_zC8wl8rT1f0xr", "طبعة 2017"),
    VerifiedBook("العلوم – الجزء الثاني", "السادس الأساسي", "العلوم", 0, "https://drive.google.com/uc?export=download&id=1dY1hTk_TB7gri12lVvi0EoVQNFK1GqWu", "طبعة 2017"),
    VerifiedBook("التاريخ", "السادس الأساسي", "التاريخ", 0, "https://drive.google.com/uc?export=download&id=1djoRxE8FvRFb1AX7DlFCD0IdaWYgWVxZ", "طبعة 2017"),
    VerifiedBook("الجغرافيا", "السادس الأساسي", "الجغرافيا", 0, "https://drive.google.com/uc?export=download&id=1MVZUTnFEZBURLNdtTf-rsHQ9Y4w84I-Q", "طبعة 2017"),
    VerifiedBook("التربية الوطنية", "السادس الأساسي", "التربية الوطنية", 0, "https://drive.google.com/uc?export=download&id=18ydoF3QG4ZLJ4MugTcReirk1uHCpJuYU", "طبعة 2017"),
    VerifiedBook("لغتي العربية – الجزء الأول", "السابع الأساسي", "اللغة العربية", 0, "https://drive.google.com/uc?export=download&id=1irGvHc6slZido_d-evfXY11ea39_dyrZ", "طبعة 2017"),
    VerifiedBook("لغتي العربية – الجزء الثاني", "السابع الأساسي", "اللغة العربية", 0, "https://drive.google.com/uc?export=download&id=18VQWW8F7q8irUeyC2vbSbRLm9xnm_vh7", "طبعة 2014"),
    VerifiedBook("القرآن الكريم وعلومه", "السابع الأساسي", "القرآن الكريم", 0, "https://drive.google.com/uc?export=download&id=1tJEfhRUYf_j3iKBiarGQJxxJ_pogJla3", "طبعة 2017"),
    VerifiedBook("التربية الإسلامية – الجزء الأول", "السابع الأساسي", "التربية الإسلامية", 0, "https://drive.google.com/uc?export=download&id=1IGdxjHtUBLEcV_K2yUy1MFJ0VRkxU6hh", "طبعة 2014"),
    VerifiedBook("التربية الإسلامية – الجزء الثاني", "السابع الأساسي", "التربية الإسلامية", 0, "https://drive.google.com/uc?export=download&id=1MlCBfuGmwvjGzBYiNHh8e14P6x2JgcxG", "طبعة 2014"),
    VerifiedBook("اللغة الإنجليزية – كتاب التمارين", "السابع الأساسي", "اللغة الإنجليزية", 0, "https://drive.google.com/uc?export=download&id=13gAvKBw8clOTzb-vki7fOmpBMpky27co", "طبعة 2014"),
    VerifiedBook("اللغة الإنجليزية – كتاب الدروس", "السابع الأساسي", "اللغة الإنجليزية", 0, "https://drive.google.com/uc?export=download&id=1P4iQAYsPqKd_i_ktUo4lDmyA7kgANSlY", "طبعة 2013"),
    VerifiedBook("الرياضيات", "السابع الأساسي", "الرياضيات", 0, "https://drive.google.com/uc?export=download&id=1kjw6ipjvME9nfwiMb4ZmogaZ1prIAi4v", "طبعة 2014"),
    VerifiedBook("العلوم – الجزء الأول", "السابع الأساسي", "العلوم", 0, "https://drive.google.com/uc?export=download&id=1Y-XEMuiLkyBhoF6nJFfC3BHuUI4uxyhT", "طبعة 2014"),
    VerifiedBook("العلوم – الجزء الثاني", "السابع الأساسي", "العلوم", 0, "https://drive.google.com/uc?export=download&id=1QS6pMJwg_GJapjQoAdBtjf-2TsuuvNAZ", "طبعة 2017"),
    VerifiedBook("تاريخ الحضارات العربية القديمة – الجزء الأول", "السابع الأساسي", "التاريخ", 0, "https://drive.google.com/uc?export=download&id=1W71DofxH-YWtoRgxzkIS9gRzHVxdfEOm", "طبعة 2017"),
    VerifiedBook("تاريخ الحضارات العربية القديمة – الجزء الثاني", "السابع الأساسي", "التاريخ", 0, "https://drive.google.com/uc?export=download&id=111tFAw0Z99QUPjL0GbPAGhdmFqgXbHWL", "طبعة 2017"),
    VerifiedBook("جغرافية الأرض والبيئة", "السابع الأساسي", "الجغرافيا", 0, "https://drive.google.com/uc?export=download&id=1hFDmP-Jg-J-OvjeAe6QjPJHQXDwSwdwQ", "طبعة 2017"),
    VerifiedBook("التربية الوطنية", "السابع الأساسي", "التربية الوطنية", 0, "https://drive.google.com/uc?export=download&id=1mLiTjk_hUcEgruNLReXAvgklHmVRIX4K", "طبعة 2014"),
    VerifiedBook("لغتي العربية – الجزء الأول", "الثامن الأساسي", "اللغة العربية", 0, "https://drive.google.com/uc?export=download&id=12a4IwWNCHWvLZrtSVqc9KAyR1nKo7ka1", "طبعة 2014"),
    VerifiedBook("لغتي العربية – الجزء الثاني", "الثامن الأساسي", "اللغة العربية", 0, "https://drive.google.com/uc?export=download&id=1d6ZkdV7pplQB3Akr2hE098o4Gl_sHeC-", "طبعة 2017"),
    VerifiedBook("القرآن الكريم وعلومه", "الثامن الأساسي", "القرآن الكريم", 0, "https://drive.google.com/uc?export=download&id=1Eief-HFK_0rbsoRIDd9V56oPoNl_h9LZ", "طبعة 2017"),
    VerifiedBook("التربية الإسلامية – الجزء الأول", "الثامن الأساسي", "التربية الإسلامية", 0, "https://drive.google.com/uc?export=download&id=18A6XFZ4Idl47wzD8fzJ3yCbVhm7Y0_S7", "طبعة 2018"),
    VerifiedBook("التربية الإسلامية – الجزء الثاني", "الثامن الأساسي", "التربية الإسلامية", 0, "https://drive.google.com/uc?export=download&id=1SDLlHwQV7mvk-xGzI10c2oN2A-elcbUv", "طبعة 2017"),
    VerifiedBook("اللغة الإنجليزية – كتاب التمارين", "الثامن الأساسي", "اللغة الإنجليزية", 0, "https://drive.google.com/uc?export=download&id=1KJSa64hDOmNL7V3698UW25SsNiHc7f3U", "طبعة 2013"),
    VerifiedBook("اللغة الإنجليزية – كتاب الدروس", "الثامن الأساسي", "اللغة الإنجليزية", 0, "https://drive.google.com/uc?export=download&id=1xFMHiK2NCbD8yMvKyuxDqWUMG6C53GHp", "طبعة 2013"),
    VerifiedBook("الرياضيات – الجزء الثاني", "الثامن الأساسي", "الرياضيات", 0, "https://drive.google.com/uc?export=download&id=160PbkdQStZzUiu-gqV_hton9exu1o8_w", "طبعة 2017"),
    VerifiedBook("العلوم – الجزء الأول", "الثامن الأساسي", "العلوم", 0, "https://drive.google.com/uc?export=download&id=1H6YgRLUwy9lHm3DKjy5nx5gg8oiJrsim", "طبعة 2017"),
    VerifiedBook("العلوم – الجزء الثاني", "الثامن الأساسي", "العلوم", 0, "https://drive.google.com/uc?export=download&id=1D7jX2s8Qbel8fD-LNskSCPqIU_Uo3gjJ", "طبعة 2017"),
    VerifiedBook("تاريخ الحضارة العربية الإسلامية – الجزء الأول", "الثامن الأساسي", "التاريخ", 0, "https://drive.google.com/uc?export=download&id=18rxNW--bAB_nLXOi3uzo-0LaRkQJgSrv", "طبعة 2017"),
    VerifiedBook("تاريخ الحضارة العربية الإسلامية – الجزء الثاني", "الثامن الأساسي", "التاريخ", 0, "https://drive.google.com/uc?export=download&id=1IOrHZsMS7EN7RoUizET_nJ54n86qDtz6", "طبعة 2017"),
    VerifiedBook("جغرافية القارات", "الثامن الأساسي", "الجغرافيا", 0, "https://drive.google.com/uc?export=download&id=1KUx5IQvnNtwRVIa7TSvHxaKs-TJo02TC", "طبعة 2017"),
    VerifiedBook("التربية الوطنية", "الثامن الأساسي", "التربية الوطنية", 0, "https://drive.google.com/uc?export=download&id=1_svWQHh1y3zGQSPlKUMIXfTuvM-BxuxS", "طبعة 2017"),
    VerifiedBook("لغتي العربية – الجزء الأول", "التاسع الأساسي", "اللغة العربية", 0, "https://drive.google.com/uc?export=download&id=1v7q__Rdp-q39tjwW_LCZ_phWDXU0XGAs", "طبعة 2014"),
    VerifiedBook("لغتي العربية – الجزء الثاني", "التاسع الأساسي", "اللغة العربية", 0, "https://drive.google.com/uc?export=download&id=18DjSjNd25Td_F82IsmzEBhjenT3bHC07", "طبعة 2014"),
    VerifiedBook("القرآن الكريم وعلومه", "التاسع الأساسي", "القرآن الكريم", 0, "https://drive.google.com/uc?export=download&id=16KrBl2TKjHjd_-8ZSBCnGJT-wKoEmmcl", "طبعة 2014"),
    VerifiedBook("التربية الإسلامية – الجزء الأول", "التاسع الأساسي", "التربية الإسلامية", 0, "https://drive.google.com/uc?export=download&id=1ynJXqRwRq5VM54gI6RiW0lAPcdPQgTqT", "طبعة 2017"),
    VerifiedBook("التربية الإسلامية – الجزء الثاني", "التاسع الأساسي", "التربية الإسلامية", 0, "https://drive.google.com/uc?export=download&id=14lTHLe_VGy0EIvFtIRcI6CJf4nNi43M_", "طبعة 2017"),
    VerifiedBook("اللغة الإنجليزية – كتاب التمارين", "التاسع الأساسي", "اللغة الإنجليزية", 0, "https://drive.google.com/uc?export=download&id=1FtngsmxnK2DedPJlM49UOUmpW4Qt5il5", "طبعة 2013"),
    VerifiedBook("الرياضيات – الجزء الأول", "التاسع الأساسي", "الرياضيات", 0, "https://drive.google.com/uc?export=download&id=1ioa7gRC1yvXlok7DfW3uC5CGnod_0chS", "طبعة 2017"),
    VerifiedBook("الرياضيات – الجزء الثاني", "التاسع الأساسي", "الرياضيات", 0, "https://drive.google.com/uc?export=download&id=1xUXTbGeCQUxFgCVJ3YtYGKN7o7kKwUL4", "طبعة 2017"),
    VerifiedBook("العلوم – الجزء الأول", "التاسع الأساسي", "العلوم", 0, "https://drive.google.com/uc?export=download&id=1jyrePAPLyEZ4E3M9cX71IV3pbqNnhuBz", "طبعة 2017"),
    VerifiedBook("العلوم – الجزء الثاني", "التاسع الأساسي", "العلوم", 0, "https://drive.google.com/uc?export=download&id=1Io71R5u115oX9A2oWPlR-N22RWz4WLtA", "طبعة 2017"),
    VerifiedBook("التاريخ – الجزء الأول", "التاسع الأساسي", "التاريخ", 0, "https://drive.google.com/uc?export=download&id=1lRWEpZiSvuL6KKM8Z6fS3P2R9r5xGHfD", "طبعة 2017"),
    VerifiedBook("التاريخ – الجزء الثاني", "التاسع الأساسي", "التاريخ", 0, "https://drive.google.com/uc?export=download&id=1dEWwgM6bbJHCZv6pkKvdukkiG3bdhPXU", "طبعة 2017"),
    VerifiedBook("الجغرافيا", "التاسع الأساسي", "الجغرافيا", 0, "https://drive.google.com/uc?export=download&id=1Losi2tA0KN3r40EhISPf8EKTiaD9ZSQ2", "طبعة 2017"),
    VerifiedBook("التربية الوطنية", "التاسع الأساسي", "التربية الوطنية", 0, "https://drive.google.com/uc?export=download&id=1Kl87LqSzEU1VkbqPRDw5fuzsQ2fhx8v5", "طبعة 2018"),
    VerifiedBook("القراءة – الجزء الأول", "الثاني الثانوي", "اللغة العربية", 0, "https://drive.google.com/uc?export=download&id=1EDqUGVClooBGWjyzlV2vBnK1EcEuJbTW", "طبعة 2017 – عدن"),
    VerifiedBook("القراءة – الجزء الثاني", "الثاني الثانوي", "اللغة العربية", 0, "https://drive.google.com/uc?export=download&id=18-3nehB_n-NotkxIGlZrgPKmSTT1PmYQ", "طبعة 2017 – عدن"),
    VerifiedBook("الأدب والنصوص والبلاغة – الجزء الأول", "الثاني الثانوي", "اللغة العربية", 0, "https://drive.google.com/uc?export=download&id=18VX0UYtonDOsgqxyA1kMHkGyDu-HjTb-", "طبعة 2018 – عدن"),
    VerifiedBook("الأدب والنصوص والبلاغة – الجزء الثاني", "الثاني الثانوي", "اللغة العربية", 0, "https://drive.google.com/uc?export=download&id=1OBsfX5rAKYNjSWp7pNPfR4LPqfD1wYVa", "طبعة 2017 – عدن"),
    VerifiedBook("الرياضيات – التمارين – القسم الأدبي", "الثاني الثانوي", "الرياضيات", 0, "https://drive.google.com/uc?export=download&id=1f51KOAQFgAgEETcBDFVtlRB49qMZ-hs4", "طبعة 2017 – عدن"),
    VerifiedBook("الرياضيات – التمارين – القسم العلمي", "الثاني الثانوي", "الرياضيات", 0, "https://drive.google.com/uc?export=download&id=1mfkL-j4Vvlz7LvsnLCjVvQHMdjoAdBwu", "طبعة 2017 – عدن"),
    VerifiedBook("الرياضيات – الجزء الأول – القسم العلمي", "الثاني الثانوي", "الرياضيات", 0, "https://drive.google.com/uc?export=download&id=12IFlq06rbHKfrGPBtZcTZA156CejYugy", "طبعة 2017 – عدن"),
    VerifiedBook("الرياضيات – الجزء الثاني – القسم العلمي", "الثاني الثانوي", "الرياضيات", 0, "https://drive.google.com/uc?export=download&id=1BZpt6MytvrVZQImCWGz-AbcgbTyDAaFy", "طبعة 2017 – عدن"),
    VerifiedBook("الرياضيات – القسم الأدبي", "الثاني الثانوي", "الرياضيات", 0, "https://drive.google.com/uc?export=download&id=1ldukDSPa5ZboslHH98oIl3LH1O7_k_tK", "طبعة 2017 – عدن"),
    VerifiedBook("الفيزياء – الأنشطة والتجارب العلمية", "الثاني الثانوي", "الفيزياء", 0, "https://drive.google.com/uc?export=download&id=1NyGEGRJcFATjAX2MTmu2fIBSH7YjDb9o", "طبعة 2017 – عدن"),
    VerifiedBook("الكيمياء – الأنشطة والتجارب العلمية", "الثاني الثانوي", "الكيمياء", 0, "https://drive.google.com/uc?export=download&id=1g-B9tiQn8n6hEB8WzZEpRsjx_Tug5-fh", "طبعة 2017 – عدن"),
    VerifiedBook("الكيمياء – القسم العلمي", "الثاني الثانوي", "الكيمياء", 0, "https://drive.google.com/uc?export=download&id=1iScZ21fdQLt_6JZkYnmZn1h_9XrpU6hK", "طبعة 2017 – عدن"),
    VerifiedBook("الأحياء – الأنشطة والتجارب العلمية", "الثاني الثانوي", "الأحياء", 0, "https://drive.google.com/uc?export=download&id=1e7mWhXDomsQGgx-Aa3o9gvdiV5S9ESlT", "طبعة 2017 – عدن"),
    VerifiedBook("الأحياء – القسم العلمي", "الثاني الثانوي", "الأحياء", 0, "https://drive.google.com/uc?export=download&id=1jBYIHymtKSU-DIdRB3px88qlNnF0Y8R1", "طبعة 2017 – عدن"),
    VerifiedBook("التاريخ – الجزء الأول – القسم الأدبي", "الثاني الثانوي", "التاريخ", 0, "https://drive.google.com/uc?export=download&id=1Bno-rCoibTfzWtqSH7adnG0ZQclv6dQ-", "طبعة 2017 – عدن"),
    VerifiedBook("علم الاجتماع – القسم الأدبي", "الثاني الثانوي", "علم الاجتماع", 0, "https://drive.google.com/uc?export=download&id=1G5pTCJnGE5boX_dZBi-YIPAtcRDuaGDD", "طبعة 2017 – عدن"),
    VerifiedBook("الحاسوب", "الثاني الثانوي", "الحاسوب", 0, "https://drive.google.com/uc?export=download&id=1l7_dvm7z7Ir5E0Skm7ThXM6HvYYt1BgV", "طبعة 2017 – عدن"),
    VerifiedBook("السيرة – الجزء الأول", "الثاني الثانوي", "التربية الإسلامية", 41, "https://drive.google.com/uc?export=download&id=1HJshhlN3RA1vpwDuWIGj6PNy9l69eJzf"),
    VerifiedBook("السيرة – الترم الثاني", "الثاني الثانوي", "التربية الإسلامية", 58, "https://drive.google.com/uc?export=download&id=1txzGlexph-b4QN-dvIeAUGQUSG0eqqYI"),
    VerifiedBook("الإيمان", "الثاني الثانوي", "التربية الإسلامية", 94, "https://drive.google.com/uc?export=download&id=1rJWvsc2wlOFfDVihRsAs-KxZkpCvHr1h"),
    VerifiedBook("الحديث والفقه – الجزء الثاني", "الثاني الثانوي", "التربية الإسلامية", 106, "https://drive.google.com/uc?export=download&id=1Hvhv_ekz11VjzYOjPMH9ec1OF840jImp"),
    VerifiedBook("القرآن الكريم وعلومه – الجزء الأول", "الثاني الثانوي", "القرآن الكريم", 114, "https://drive.google.com/uc?export=download&id=1A46f_umuDQMkAAAVXJI5f-0X7BtgUUx0"),
    VerifiedBook("السيرة", "الثالث الثانوي", "التربية الإسلامية", 75, "https://drive.google.com/uc?export=download&id=17QmQD4X6K5Lll6uFnIIAIyf_GBeitWim"),
    VerifiedBook("الحديث والفقه", "الثالث الثانوي", "التربية الإسلامية", 186, "https://drive.google.com/uc?export=download&id=1LdHuIigaVTnM27mAbzYhjcsjQgyFkkVO"),
    VerifiedBook("الإيمان", "الثالث الثانوي", "التربية الإسلامية", 0, "https://drive.google.com/uc?export=download&id=1yAF-LPsbI_yR8TkUVCiJCXN86LkxXCL2"),
    VerifiedBook("القرآن الكريم", "الثالث الثانوي", "القرآن الكريم", 189, "https://drive.google.com/uc?export=download&id=1NMJ-GAj8KXA93CxWZLiVVja0cWLOVKEV"),
    VerifiedBook("الأدب والنصوص والنقد", "الثالث الثانوي", "اللغة العربية", 220, "https://drive.google.com/uc?export=download&id=1D4Y6VkJK4zWqkVbj4GyHU4dvaC2kddsn"),
    VerifiedBook("النحو والصرف", "الثالث الثانوي", "اللغة العربية", 205, "https://drive.google.com/uc?export=download&id=1QARbS5g7DGMaSwfhPb1NX_5jjvX-vgT-"),
    VerifiedBook("القراءة", "الثالث الثانوي", "اللغة العربية", 104, "https://drive.google.com/uc?export=download&id=1-J0Ttwd4fldNQPVcua7fcXuXdSiO9HDL"),
    VerifiedBook("الحديث والفقه – الجزء الأول", "الثاني الثانوي", "التربية الإسلامية", 90, "https://drive.google.com/uc?export=download&id=1gLEF37VmTi3f7c_saApI-VQlUIcCMM50"),
    VerifiedBook("القرآن الكريم وعلومه – الجزء الثاني", "الثاني الثانوي", "القرآن الكريم", 87, "https://drive.google.com/uc?export=download&id=1p7O8kdfH1S00jpBfq6ah7sZS-iKG6EIy"),
    VerifiedBook("النحو والصرف – الجزء الأول", "الثاني الثانوي", "اللغة العربية", 120, "https://drive.google.com/uc?export=download&id=1v9DVp5hJuwIUZy5dn2pjPuroZzDteX9G"),
    VerifiedBook("النحو والصرف – الجزء الثاني", "الثاني الثانوي", "اللغة العربية", 110, "https://drive.google.com/uc?export=download&id=1z74ojXtuEstKfKuM2gLPk0PrGm7XNpgf"),
    VerifiedBook("اللغة الإنجليزية – كتاب الدروس (English Pupil’s)", "الثاني الثانوي", "اللغة الإنجليزية", 72, "https://drive.google.com/uc?export=download&id=1kYYhL3rJe-JKI5e6HTc38E6DxZKuZm49", "طبعة 2017 – عدن"),
    VerifiedBook("اللغة الإنجليزية – كتاب التمارين (English Workbook)", "الثاني الثانوي", "اللغة الإنجليزية", 144, "https://drive.google.com/uc?export=download&id=14DoEbkrMMM91fhOnxDXW90PtECbngeTC", "طبعة 2017 – عدن"),
    VerifiedBook("الفيزياء – القسم العلمي", "الثاني الثانوي", "الفيزياء", 0, "https://drive.google.com/uc?export=download&id=1w5m030N_ZDcACcUvyFwsAFTuzvaHpbmn", "طبعة 2017 – عدن"),
    VerifiedBook("الجغرافيا", "الثاني الثانوي", "الجغرافيا", 194, "https://drive.google.com/uc?export=download&id=1ZRBbXEtfzH2PVSVtllfW7MaYePEcskL-", "طبعة 2017 – عدن"),
    VerifiedBook("التاريخ – الجزء الثاني", "الثاني الثانوي", "التاريخ", 113, "https://drive.google.com/uc?export=download&id=1DecBOx2iXVkkJ0i8tP06Q4oqScVJeD7o", "طبعة 2017 – عدن"),
    VerifiedBook("اللغة الإنجليزية – كتاب التمارين", "الثالث الثانوي", "اللغة الإنجليزية", 0, "https://drive.google.com/uc?export=download&id=1PxgxeO0OXpqr6I40EkU47UxNXhvy-XGm", "طبعة 2006 – عدن"),
    VerifiedBook("اللغة الإنجليزية – كتاب الدروس", "الثالث الثانوي", "اللغة الإنجليزية", 0, "https://drive.google.com/uc?export=download&id=1l9-MYQIghbmXTEwmoAuCQAvBJ2k3Jj4e", "طبعة 2006 – عدن"),
    VerifiedBook("الرياضيات – التمارين – القسم الأدبي", "الثالث الثانوي", "الرياضيات", 0, "https://drive.google.com/uc?export=download&id=1e4mBY7RXDLtiUZBcNQQozCGQb8QQHudO", "طبعة 2017 – عدن"),
    VerifiedBook("الرياضيات – التمارين – القسم العلمي", "الثالث الثانوي", "الرياضيات", 0, "https://drive.google.com/uc?export=download&id=1GnRcgdCMcK8nkvagT-oR08xanMlnYn5-", "طبعة 2017 – عدن"),
    VerifiedBook("الرياضيات – القسم الأدبي", "الثالث الثانوي", "الرياضيات", 0, "https://drive.google.com/uc?export=download&id=1-Szs5j3XIAzr8ulmZwWjvRjoG7BMfJLe", "طبعة 2017 – عدن"),
    VerifiedBook("الرياضيات – القسم العلمي", "الثالث الثانوي", "الرياضيات", 0, "https://drive.google.com/uc?export=download&id=1lXyTbqKwgzUYVHXOWQ_u_vo2Y_7PTOhm", "طبعة 2017 – عدن"),
    VerifiedBook("الفيزياء", "الثالث الثانوي", "الفيزياء", 0, "https://drive.google.com/uc?export=download&id=1QHBJGDDyLw5t6-DhHclNrBfjv3cRFwso", "طبعة 2017 – عدن"),
    VerifiedBook("الفيزياء – الأنشطة", "الثالث الثانوي", "الفيزياء", 0, "https://drive.google.com/uc?export=download&id=1kO40E2MWy9SbRmYyMMc-DVNyNeNgOgzO", "طبعة 2017 – عدن"),
    VerifiedBook("الكيمياء", "الثالث الثانوي", "الكيمياء", 0, "https://drive.google.com/uc?export=download&id=1npbDViLDo2IkBPZUdzP61CINKosYc1fS", "طبعة 2017 – عدن"),
    VerifiedBook("الكيمياء – الأنشطة", "الثالث الثانوي", "الكيمياء", 0, "https://drive.google.com/uc?export=download&id=1RtEeSv1rfh614CBpXU3Ze0FX6XrARNvp", "طبعة 2017 – عدن"),
    VerifiedBook("الأحياء", "الثالث الثانوي", "الأحياء", 0, "https://drive.google.com/uc?export=download&id=1R3thzGzkqsx70MAeCwsl-K9iSc1N3r4J", "طبعة 2017 – عدن"),
    VerifiedBook("الأحياء – الأنشطة", "الثالث الثانوي", "الأحياء", 0, "https://drive.google.com/uc?export=download&id=1-ivUF40rHfVrGetvzBb-Mr28_lNX7i7O", "طبعة 2017 – عدن"),
    VerifiedBook("التاريخ", "الثالث الثانوي", "التاريخ", 0, "https://drive.google.com/uc?export=download&id=1FYbqa49PazkMZhbMqtcWeaESt_Pwobcw", "طبعة 2017 – عدن"),
    VerifiedBook("علم الخرائط", "الثالث الثانوي", "علم الخرائط", 0, "https://drive.google.com/uc?export=download&id=1iu4wBe8tutytS_wcKp0z3moO3CxL_6w4", "طبعة 2017 – عدن"),
    VerifiedBook("علم النفس", "الثالث الثانوي", "علم النفس", 0, "https://drive.google.com/uc?export=download&id=1n5tKIr4toav3xulv8SwSqEJFQpNpbNaK", "طبعة 2017 – عدن"),
    VerifiedBook("مبادئ الفلسفة", "الثالث الثانوي", "الفلسفة", 0, "https://drive.google.com/uc?export=download&id=1K-8KhFD3stMXvEIw7n6Zu4nr3iui3zq9", "طبعة 2017 – عدن"),
    VerifiedBook("الجغرافيا", "الثالث الثانوي", "الجغرافيا", 0, "https://drive.google.com/uc?export=download&id=1qicjE2xJDk9-YoGaSuW38V4MxNXnpPMm", "طبعة 2017 – عدن")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { HamdanApp() }
    }
}

@Composable
fun HamdanApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("hamdan_settings", android.content.Context.MODE_PRIVATE) }
    var favoriteUrls by remember {
        mutableStateOf(prefs.getStringSet("favorite_urls", emptySet())?.toSet() ?: emptySet())
    }
    fun toggleFavorite(url: String) {
        val updated = if (url in favoriteUrls) favoriteUrls - url else favoriteUrls + url
        favoriteUrls = updated
        prefs.edit().putStringSet("favorite_urls", updated).apply()
    }
    var tab by remember { mutableStateOf("الرئيسية") }
    var selectedGrade by remember { mutableStateOf<String?>(null) }
    var query by remember { mutableStateOf("") }
    val grades = listOf(
        "الأول الأساسي", "الثاني الأساسي", "الثالث الأساسي",
        "الرابع الأساسي", "الخامس الأساسي", "السادس الأساسي",
        "السابع الأساسي", "الثامن الأساسي", "التاسع الأساسي",
        "الأول الثانوي", "الثاني الثانوي", "الثالث الثانوي"
    )
    var showOpeningScreen by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(2600)
        showOpeningScreen = false
    }
    MaterialTheme(colorScheme = lightColorScheme(
        primary = Blue, secondary = Color(0xFFD4A72C),
        background = Color(0xFFF8FAFC), surface = Color.White
    )) {
        if (showOpeningScreen) {
            OpeningScreen()
        } else {
        Scaffold(
            containerColor = Color(0xFFF8FAFC),
            bottomBar = {
                NavigationBar(containerColor = Color.White) {
                    val tabs = listOf(
                        Triple("الرئيسية", Icons.Default.Home, "home"),
                        Triple("الكتب", Icons.Default.Book, "books"),
                        Triple("المفضلة", Icons.Default.Favorite, "fav"),
                        Triple("التنزيلات", Icons.Default.Download, "downloads")
                    )
                    tabs.forEach { (label, icon, _) ->
                        NavigationBarItem(
                            selected = tab == label,
                            onClick = { tab = label; selectedGrade = null },
                            icon = { Icon(icon, contentDescription = label) },
                            label = { Text(label, fontSize = 11.sp) }
                        )
                    }
                }
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).background(Color(0xFFF8FAFC))) {
                Header()
                when (tab) {
                    "الرئيسية" -> HomeScreen(grades) { selectedGrade = it; tab = "الكتب" }
                    "الكتب" -> BooksScreen(grades, selectedGrade, query, favoriteUrls, { query = it }, { selectedGrade = it }, ::toggleFavorite)
                    "المفضلة" -> FavoritesScreen(favoriteUrls, ::toggleFavorite)
                    else -> DownloadsScreen()
                }
            }
        }
        }
    }
}

@Composable
private fun OpeningScreen() {
    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFF064E3B)).padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_hamdan_logo),
            contentDescription = "شعار همدان علي",
            modifier = Modifier.size(172.dp),
            contentScale = ContentScale.Fit
        )
        Spacer(Modifier.height(28.dp))
        Text("همدان علي", color = Color(0xFFFFD76A), fontSize = 34.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.height(16.dp))
        Text("سجل صانع التطبيق", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        Text("همدان علي", color = Color(0xFFFFD76A), fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(22.dp))
        Text("مكتبتك المدرسية اليمنية", color = Color(0xFFD1FAE5), fontSize = 15.sp)
    }
}

@Composable
private fun Header() {
    Column(Modifier.fillMaxWidth().background(Navy).padding(horizontal = 20.dp, vertical = 20.dp)) {
        Text("همدان علي", color = Color(0xFFFFD76A), fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
        Text("مكتبتك المدرسية اليمنية", color = Color(0xFFD1FAE5), fontSize = 14.sp)
        Spacer(Modifier.height(14.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Book, contentDescription = null, tint = Color(0xFFFBBF24))
            Spacer(Modifier.width(8.dp))
            Text("المناهج الحكومية اليمنية – عدن", color = Color.White, fontSize = 13.sp)
        }
    }
}

@Composable
private fun HomeScreen(grades: List<String>, onGrade: (String) -> Unit) {
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Sky), shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(18.dp)) {
                    Text("ابدأ من صفك الدراسي", color = Navy, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text("اختر الصف لعرض المواد والكتب المتاحة.", color = Muted)
                }
            }
        }
        item { SectionTitle("المرحلة الأساسية") }
        items(grades.take(9)) { GradeCard(it) { onGrade(it) } }
        item { SectionTitle("المرحلة الثانوية") }
        items(grades.takeLast(3)) { GradeCard(it) { onGrade(it) } }
        item {
            Text("لن نعرض كتاباً أو حلاً قبل التحقق من مطابقته لمنهج عدن والصف والطبعة.", color = Muted, fontSize = 12.sp, modifier = Modifier.padding(vertical = 8.dp))
        }
    }
}

@Composable
private fun BooksScreen(grades: List<String>, selectedGrade: String?, query: String, favoriteUrls: Set<String>, onQuery: (String) -> Unit, onGrade: (String?) -> Unit, onToggleFavorite: (String) -> Unit) {
    val context = LocalContext.current
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        OutlinedTextField(
            value = query, onValueChange = onQuery, modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("ابحث عن كتاب أو مادة") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true, shape = RoundedCornerShape(16.dp)
        )
        Spacer(Modifier.height(12.dp))
        Text("اختر الصف", fontWeight = FontWeight.Bold, color = Ink, fontSize = 18.sp)
        Spacer(Modifier.height(8.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (selectedGrade == null) {
                item {
                    SectionTitle("الكتب المتاحة الآن")
                    Text("إجمالي الكتب المدرجة: ${verifiedAdenBooks.size} كتاباً. اختر صفاً لتصفية الكتب.", color = Muted, fontSize = 12.sp)
                }
            } else {
                item {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(selectedGrade, color = Navy, fontSize = 19.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        TextButton(onClick = { onGrade(null) }) { Text("كل الصفوف") }
                    }
                }
            }
            val booksForGrade = verifiedAdenBooks.filter {
                (selectedGrade == null || it.grade == selectedGrade) &&
                (query.isBlank() || it.title.contains(query, true) || it.subject.contains(query, true))
            }
            if (booksForGrade.isNotEmpty()) {
                if (selectedGrade != null) item { SectionTitle("الكتب المتاحة في هذا الصف") }
                items(booksForGrade) { book ->
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable {
                            val downloadId = enqueueBookDownload(context, book)
                            Toast.makeText(context, "بدأ تنزيل الكتاب (رقم $downloadId). بعد اكتماله افتح تبويب التنزيلات لقراءته داخل التطبيق.", Toast.LENGTH_LONG).show()
                        },
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(book.title, color = Ink, fontWeight = FontWeight.Bold)
                                Text("${book.grade} • ${book.subject}" + if (book.pages > 0) " • ${book.pages} صفحة" else "", color = Muted, fontSize = 12.sp)
                                if (book.edition.isNotBlank()) Text(book.edition, color = Muted, fontSize = 11.sp)
                                Spacer(Modifier.height(6.dp))
                                Text("اضغط لتنزيله وقراءته داخل التطبيق", color = Blue, fontSize = 13.sp)
                            }
                            if (book.sourceUrl.contains("drive.google.com/uc?") || book.sourceUrl.substringBefore("?").endsWith(".pdf", ignoreCase = true)) {
                                IconButton(onClick = {
                                    val downloadId = enqueueBookDownload(context, book)
                                    Toast.makeText(context, "بدأ تنزيل الكتاب (رقم $downloadId). افتح تبويب التنزيلات بعد اكتماله.", Toast.LENGTH_LONG).show()
                                }) { {
                                    Icon(Icons.Default.Download, contentDescription = "تنزيل الكتاب", tint = Blue)
                                }
                            }
                            IconButton(onClick = { onToggleFavorite(book.sourceUrl) }) {
                                Icon(
                                    if (book.sourceUrl in favoriteUrls) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = "تبديل المفضلة",
                                    tint = if (book.sourceUrl in favoriteUrls) Color(0xFFDC2626) else Muted
                                )
                            }
                        }
                    }
                }
            } else if (selectedGrade != null) {
                item {
                    EmptyScreen("لا توجد كتب مضافة لهذا الصف بعد", "لم نعثر بعد على ملفات موثوقة لهذا الصف من منهج عدن. لن نضع كتباً غير مؤكدة.")
                }
            } else {
                item { Text("لا توجد نتائج تطابق البحث.", color = Muted) }
            }
            if (selectedGrade == null) {
                item { SectionTitle("تصفح حسب الصف") }
                items(grades) { grade -> GradeCard(grade) { onGrade(grade) } }
            }
            item {
                Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Column(Modifier.padding(16.dp)) {
                        Text("تنبيه حول الملفات", fontWeight = FontWeight.Bold, color = Ink)
                        Spacer(Modifier.height(4.dp))
                        Text("نزّل الكتاب أولاً، ثم افتح تبويب التنزيلات واضغط على الكتاب بعد اكتمال التنزيل لقراءته داخل التطبيق دون إنترنت. لم نعثر بعد على نسخ حلول موثقة.", color = Muted, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}


@Composable
private fun FavoritesScreen(favoriteUrls: Set<String>, onToggleFavorite: (String) -> Unit) {
    val context = LocalContext.current
    val savedBooks = verifiedAdenBooks.filter { it.sourceUrl in favoriteUrls }
    if (savedBooks.isEmpty()) {
        EmptyScreen("المفضلة", "لم تضف أي كتاب بعد. افتح تبويب الكتب واضغط علامة القلب بجانب الكتاب.")
    } else {
        LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(savedBooks) { book ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable {
                        val downloadId = enqueueBookDownload(context, book)
                            Toast.makeText(context, "بدأ تنزيل الكتاب (رقم $downloadId). بعد اكتماله افتح تبويب التنزيلات لقراءته داخل التطبيق.", Toast.LENGTH_LONG).show()
                    },
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(book.title, color = Ink, fontWeight = FontWeight.Bold)
                            Text("${book.grade} • ${book.subject}", color = Muted, fontSize = 12.sp)
                            Text("تنزيل وقراءة داخل التطبيق", color = Blue, fontSize = 13.sp)
                        }
                        IconButton(onClick = { onToggleFavorite(book.sourceUrl) }) {
                            Icon(Icons.Default.Favorite, contentDescription = "إزالة من المفضلة", tint = Color(0xFFDC2626))
                        }
                    }
                }
            }
        }
    }
}

private data class DownloadEntry(
    val id: Long,
    val title: String,
    val status: Int
)

private fun readDownloadEntries(manager: DownloadManager): List<DownloadEntry> {
    val entries = mutableListOf<DownloadEntry>()
    val cursor = manager.query(DownloadManager.Query())
    cursor.use {
        val idColumn = it.getColumnIndex(DownloadManager.COLUMN_ID)
        val titleColumn = it.getColumnIndex(DownloadManager.COLUMN_TITLE)
        val statusColumn = it.getColumnIndex(DownloadManager.COLUMN_STATUS)
        while (it.moveToNext()) {
            if (idColumn >= 0 && titleColumn >= 0 && statusColumn >= 0) {
                entries.add(
                    DownloadEntry(
                        it.getLong(idColumn),
                        it.getString(titleColumn) ?: "كتاب بدون اسم",
                        it.getInt(statusColumn)
                    )
                )
            }
        }
    }
    return entries.sortedByDescending { it.id }
}

@Composable
private fun DownloadsScreen() {
    val context = LocalContext.current
    val manager = remember { context.getSystemService(DownloadManager::class.java) }
    var entries by remember { mutableStateOf(readDownloadEntries(manager)) }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("التنزيلات", color = Navy, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            TextButton(onClick = { entries = readDownloadEntries(manager) }) { Text("تحديث القائمة") }
        }
        if (entries.isEmpty()) {
            EmptyScreen("لا توجد تنزيلات بعد", "نزّل كتاباً من تبويب الكتب، ثم ارجع إلى هنا لفتحه دون إنترنت.")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(entries) { entry ->
                    val completed = entry.status == DownloadManager.STATUS_SUCCESSFUL
                    val statusText = when (entry.status) {
                        DownloadManager.STATUS_SUCCESSFUL -> "اكتمل التنزيل • اضغط للقراءة"
                        DownloadManager.STATUS_FAILED -> "فشل التنزيل • أعد المحاولة من قائمة الكتب"
                        DownloadManager.STATUS_PAUSED -> "التنزيل متوقف مؤقتاً"
                        DownloadManager.STATUS_PENDING, DownloadManager.STATUS_RUNNING -> "جارٍ التنزيل"
                        else -> "حالة غير معروفة"
                    }
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable(enabled = completed) {
                            context.startActivity(
                                Intent(context, PdfReaderActivity::class.java).putExtra(
                                    PdfReaderActivity.EXTRA_DOWNLOAD_ID,
                                    entry.id
                                ).putExtra(PdfReaderActivity.EXTRA_TITLE, entry.title)
                            )
                        },
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(Modifier.fillMaxWidth().padding(14.dp)) {
                            Text(entry.title, color = Ink, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(4.dp))
                            Text(statusText, color = if (completed) Blue else Muted, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GradeCard(grade: String, onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().clickable { onClick() }, shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)) {
        Row(Modifier.padding(horizontal = 16.dp, vertical = 15.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(42.dp).background(Sky, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Book, contentDescription = null, tint = Blue)
            }
            Spacer(Modifier.width(12.dp))
            Text(grade, modifier = Modifier.weight(1f), color = Ink, fontWeight = FontWeight.SemiBold)
            Text("عرض", color = Blue, fontSize = 13.sp)
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, color = Navy, fontSize = 18.sp, fontWeight = FontWeight.Bold)
}

@Composable
private fun EmptyScreen(title: String, message: String) {
    Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Icon(Icons.Default.Book, contentDescription = null, tint = Blue, modifier = Modifier.size(48.dp))
        Spacer(Modifier.height(12.dp))
        Text(title, color = Ink, fontSize = 21.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text(message, color = Muted)
    }
}

// Catalog links for second secondary grade reconciled with the Aden PDF index.
