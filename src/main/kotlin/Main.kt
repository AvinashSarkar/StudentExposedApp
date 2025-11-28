import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.SchemaUtils
import org.jetbrains.exposed.v1.jdbc.deleteWhere
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.select
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import org.jetbrains.exposed.v1.jdbc.update

fun main() {
    Database.connect("jdbc:sqlite:students.db", "org.sqlite.JDBC")
    transaction {
        SchemaUtils.create(Students)
    }
}

fun insertStudent(name: String, course: String, mark: Int): Int {
    var generatedId = -1

    transaction {
        generatedId = Students.insert {
            it[Students.name] = name
            it[Students.course] = course
            it[Students.mark] = mark
        }[Students.id]
    }
    return generatedId
}

fun searchForStudentsByCourse(course: String): List<Student> {
    var studentList = listOf<Student>()
   transaction {
        studentList =  Students.selectAll().where { Students.course eq course }
            .map {
                Student(
                    it[Students.id],
                    it[Students.name],
                    it[Students.course],
                    it[Students.mark]
                )
            }
    }
    return studentList
}

fun searchForStudentsById(id: Int): Student? {
    // Declare a variable to return
    var foundStudent: Student? = null
    transaction {
        val resultRow = Students.selectAll().where { Students.id eq id }
            .singleOrNull()
        resultRow?.let {
            foundStudent = Student(
                it[Students.id],
                it[Students.name],
                it[Students.course],
                it[Students.mark]

            )
        }
    }
    return foundStudent
}

fun deleteStudent(id: Int): Boolean {
    var nDeletedRows = 0
    transaction {
        nDeletedRows = Students.deleteWhere { Students.id eq id }
    }
    return nDeletedRows == 1
}

fun updateStudent(id: Int, newName: String, newCourse: String, newMark: Int): Boolean {
    return transaction {
        Students.update({ Students.id eq id }) {
            it[name] = newName
            it[course] = newCourse
            it[mark] = newMark
        } > 0
    }
}