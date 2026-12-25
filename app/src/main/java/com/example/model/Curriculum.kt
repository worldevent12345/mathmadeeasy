package com.example.model

data class Lesson(
    val id: String,
    val title: String,
    val levelNumber: Int, // 1, 2, 3, 4
    val levelName: String,
    val category: String,
    val difficulty: String, // "Beginner", "Intermediate", "Advanced", "Olympiad"
    val introduction: String,
    val learningObjectives: List<String>,
    val explanation: String,
    val formulas: List<String>,
    val examples: List<LessonExample>,
    val practiceQuestions: List<LessonPractice>,
    val relatedLessons: List<String>
)

data class LessonExample(
    val problem: String,
    val given: String,
    val toFind: String,
    val formulaUsed: String,
    val steps: List<String>,
    val solution: String,
    val explanation: String
)

data class LessonPractice(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class MathTrick(
    val id: String,
    val title: String,
    val category: String,
    val shortDescription: String,
    val explanation: String,
    val steps: List<String>,
    val examples: List<TrickExample>,
    val testQuestion: String,
    val testAnswer: String
)

data class TrickExample(
    val expression: String,
    val mentalSteps: String,
    val result: String
)

data class FormulaItem(
    val id: String,
    val name: String,
    val category: String, // "Arithmetic", "Algebra", "Geometry", "Trigonometry", "Calculus", "Probability", "Statistics", "Mensuration", "Coordinate Geometry"
    val formulaExpression: String,
    val variables: Map<String, String>,
    val explanation: String,
    val solvedExample: String,
    val relatedFormulas: List<String>
)

data class QuizQuestion(
    val id: String,
    val topic: String,
    val level: Int,
    val difficulty: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)
