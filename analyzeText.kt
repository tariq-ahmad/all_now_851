import java.io.File
import java.io.IOException
import java.nio.file.Files
import java.nio.file.Paths


/**
 * Main function to analyze a text file and provide statistical insights about the words used.
 *
 * Features:
 * - Reads an input file line by line to efficiently handle large files.
 * - Cleans the text by removing single quotes and splitting lines into words using regex.
 * - Excludes common prepositions, pronouns, conjunctions, and articles from analysis.
 * - Outputs:
 *   - Total word count (excluding filtered words).
 *   - Total unique word count (excluding filtered words).
 *   - Top 5 most frequently used words (excluding filtered words) with their counts.
 *   - A list of unique words sorted alphabetically (excluding filtered words).
 * - Writes the results to an output file.
 *
 * 
 */
 
fun main() {
    // Define the exclusions list for common prepositions, pronouns, conjunctions, and articles
    val exclusions = setOf(
        "i", "in", "you", "on", "so", "him", "his", "her", "they", "them", "he", "she", "at", "it", "and", "or", "but", "the", "a", "an", "of", "to", "is", "for", "with", "by", "this", "that", "as", "was", "were", "be", "been", "are", "am", "from", "has", "had", "have", "not", "can", "will", "would"
    )

    val fileName = "moby.txt"
    val outputFileName = "file_analysis_results.txt"

    val filteredWords = mutableListOf<String>()
    val startTime = System.currentTimeMillis()

    try {
        Files.lines(Paths.get(fileName)).forEach { line ->
            val cleanedLine = line.replace("'", "")
            val words = cleanedLine.lowercase().split("[^a-zA-Z']+".toRegex()).filter { it.isNotEmpty() }
            filteredWords.addAll(words.filter { it !in exclusions })
        }
    } catch (e: IOException) {
        println("Error reading input file: $e")
        return
    } catch (e: Exception) {
        println("Unexpected error: $e")
        return
    }

    // Calculate word frequencies
    val wordFrequencies = filteredWords.groupingBy { it }.eachCount()

    // Get unique words sorted alphabetically
    val uniqueWords = filteredWords.toSet().sorted()

    // Find the top 5 most frequent words
    val topFiveWords = wordFrequencies.entries.sortedByDescending { it.value }.take(5)

    try {
        // Write results to the output file
        File(outputFileName).bufferedWriter().use { writer ->
            writer.write("Total Word Count (excluding filtered words): ${filteredWords.size}\n")
            writer.write("Total Unique Word Count (excluding filtered words): ${wordFrequencies.size}\n\n")

            writer.write("Top 5 Most Frequent Words:\n")
            topFiveWords.forEach { writer.write("\t\t${it.key}: ${it.value}\n") }

            writer.write("\nUnique Words (Alphabetically Sorted):\n")
            uniqueWords.forEach { writer.write("\t\t$it\n") }
        }
        println("Results have been written to $outputFileName")
    } catch (e: IOException) {
        println("Error writing to the file: $e")
    } catch (e: Exception) {
        println("Unexpected error occurred while writing the file: $e")
    }

    println("Total processing time: ${System.currentTimeMillis() - startTime} MS")
}