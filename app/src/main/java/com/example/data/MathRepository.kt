package com.example.data

import com.example.model.*

object MathRepository {

    val lessons: List<Lesson> = listOf(
        // LEVEL 1: BASIC MATHEMATICS
        Lesson(
            id = "l1_counting",
            title = "Counting & Number Systems",
            levelNumber = 1,
            levelName = "Level 1: Basic Mathematics",
            category = "Number Sense",
            difficulty = "Beginner",
            introduction = "Counting is the foundational skill of all mathematics. Number systems provide symbolic structures for quantity representation.",
            learningObjectives = listOf(
                "Understand natural numbers (1, 2, 3...) and whole numbers (0, 1, 2...)",
                "Master place value notation: units, tens, hundreds, thousands",
                "Understand face value versus place value"
            ),
            explanation = "Every digit in a base-10 decimal system has a place value. In 4,528, 4 is in the thousands place (4 × 1000 = 4000), 5 is in the hundreds place (5 × 100 = 500), 2 is in the tens place (2 × 10 = 20), and 8 is in the units place (8 × 1 = 8).",
            formulas = listOf("Expanded form: N = d_n \u00D7 10^n + ... + d_1 \u00D7 10 + d_0"),
            examples = listOf(
                LessonExample(
                    problem = "Write 7,492 in expanded form and state the place value of 9.",
                    given = "Number: 7,492",
                    toFind = "Expanded form and place value of digit 9",
                    formulaUsed = "Value = Digit \u00D7 Position Weight",
                    steps = listOf(
                        "7 \u00D7 1,000 = 7,000",
                        "4 \u00D7 100 = 400",
                        "9 \u00D7 10 = 90",
                        "2 \u00D7 1 = 2"
                    ),
                    solution = "7,000 + 400 + 90 + 2. Place value of 9 is 90.",
                    explanation = "Digit 9 is located in the tens column, giving it a magnitude of 90."
                )
            ),
            practiceQuestions = listOf(
                LessonPractice(
                    question = "What is the place value of 6 in 36,812?",
                    options = listOf("600", "6,000", "60,000", "6"),
                    correctIndex = 1,
                    explanation = "6 is in the thousands place, so its value is 6 × 1,000 = 6,000."
                )
            ),
            relatedLessons = listOf("l1_add_sub", "l1_multiplication_tables")
        ),
        Lesson(
            id = "l1_add_sub",
            title = "Addition & Subtraction",
            levelNumber = 1,
            levelName = "Level 1: Basic Mathematics",
            category = "Arithmetic Operations",
            difficulty = "Beginner",
            introduction = "Addition combines quantities into a total (sum), while subtraction determines the difference or remaining quantity.",
            learningObjectives = listOf(
                "Master regrouping and borrowing across place values",
                "Understand the identity property of zero (a + 0 = a)",
                "Verify subtraction using inverse addition (a - b = c \u21D4 c + b = a)"
            ),
            explanation = "Column addition and subtraction align digits strictly by their decimal or integer place value. When the sum of a column exceeds 9, the tens digit carries to the adjacent left column.",
            formulas = listOf("Sum = Addend_1 + Addend_2", "Minuend - Subtrahend = Difference"),
            examples = listOf(
                LessonExample(
                    problem = "Calculate 487 + 375 with step-by-step carry.",
                    given = "Addends: 487 and 375",
                    toFind = "Sum",
                    formulaUsed = "Column Addition with Carry",
                    steps = listOf(
                        "Units: 7 + 5 = 12 (write 2, carry 1)",
                        "Tens: 8 + 7 + 1 (carry) = 16 (write 6, carry 1)",
                        "Hundreds: 4 + 3 + 1 (carry) = 8 (write 8)"
                    ),
                    solution = "862",
                    explanation = "Carried amounts were systematically added into the next higher place values."
                )
            ),
            practiceQuestions = listOf(
                LessonPractice(
                    question = "Solve: 800 - 347",
                    options = listOf("453", "463", "553", "447"),
                    correctIndex = 0,
                    explanation = "Borrowing across zeros: 800 - 347 = 453. Check: 453 + 347 = 800."
                )
            ),
            relatedLessons = listOf("l1_multiplication", "l1_counting")
        ),
        Lesson(
            id = "l1_multiplication",
            title = "Multiplication & Division",
            levelNumber = 1,
            levelName = "Level 1: Basic Mathematics",
            category = "Arithmetic Operations",
            difficulty = "Beginner",
            introduction = "Multiplication is repeated addition, and division is sharing equally or repeated subtraction.",
            learningObjectives = listOf(
                "Master the commutative property: a \u00D7 b = b \u00D7 a",
                "Learn long division with quotient and remainder",
                "Verify division: Dividend = (Divisor \u00D7 Quotient) + Remainder"
            ),
            explanation = "In division A \u00F7 B, A is the dividend and B is the divisor. When dividing integers, if there is an indivisible portion left over, it is called the remainder R, where 0 \u2264 R < B.",
            formulas = listOf("A = (B \u00D7 Q) + R, where 0 \u2264 R < B"),
            examples = listOf(
                LessonExample(
                    problem = "Divide 158 by 7 using long division.",
                    given = "Dividend = 158, Divisor = 7",
                    toFind = "Quotient and Remainder",
                    formulaUsed = "Dividend = Divisor \u00D7 Quotient + Remainder",
                    steps = listOf(
                        "15 \u00F7 7 = 2 with remainder 1",
                        "Bring down 8 to make 18",
                        "18 \u00F7 7 = 2 with remainder 4"
                    ),
                    solution = "Quotient = 22, Remainder = 4 (or 22 4/7)",
                    explanation = "7 \u00D7 22 = 154, and 154 + 4 = 158."
                )
            ),
            practiceQuestions = listOf(
                LessonPractice(
                    question = "What is 24 \u00D7 15?",
                    options = listOf("320", "360", "380", "400"),
                    correctIndex = 1,
                    explanation = "24 \u00D7 15 = 24 \u00D7 (10 + 5) = 240 + 120 = 360."
                )
            ),
            relatedLessons = listOf("l1_fractions", "l1_multiplication_tables")
        ),
        Lesson(
            id = "l1_fractions",
            title = "Fractions, Decimals & Percentages",
            levelNumber = 1,
            levelName = "Level 1: Basic Mathematics",
            category = "Rational Numbers",
            difficulty = "Intermediate",
            introduction = "Fractions represent parts of a whole. Decimals and percentages are alternative forms of the same rational value.",
            learningObjectives = listOf(
                "Convert seamlessly between fractions, decimals, and percentages",
                "Find common denominators using LCM for fraction addition",
                "Simplify fractions to lowest terms using GCD"
            ),
            explanation = "To add fractions with different denominators, determine the Least Common Multiple (LCM) of the denominators, scale the numerators, and add. To convert a fraction to a percentage, divide numerator by denominator and multiply by 100%.",
            formulas = listOf(
                "a/b + c/d = (ad + bc) / bd",
                "Percentage = (Part / Whole) \u00D7 100%"
            ),
            examples = listOf(
                LessonExample(
                    problem = "Calculate 3/4 + 2/5 and express the result as a decimal and percentage.",
                    given = "Fractions: 3/4 and 2/5",
                    toFind = "Sum as fraction, decimal, and percentage",
                    formulaUsed = "LCM Denominator Conversion",
                    steps = listOf(
                        "LCM of 4 and 5 is 20",
                        "3/4 = (3 \u00D7 5)/20 = 15/20",
                        "2/5 = (2 \u00D7 4)/20 = 8/20",
                        "15/20 + 8/20 = 23/20",
                        "23 \u00F7 20 = 1.15",
                        "1.15 \u00D7 100% = 115%"
                    ),
                    solution = "Fraction: 23/20 (or 1 3/20), Decimal: 1.15, Percentage: 115%",
                    explanation = "Exact equivalence across all three representations."
                )
            ),
            practiceQuestions = listOf(
                LessonPractice(
                    question = "What is 40% of 250?",
                    options = listOf("80", "100", "120", "90"),
                    correctIndex = 1,
                    explanation = "40% = 0.40. 0.40 \u00D7 250 = 100."
                )
            ),
            relatedLessons = listOf("l2_rational_numbers", "l2_algebra")
        ),

        // LEVEL 2: SCHOOL MATHEMATICS
        Lesson(
            id = "l2_algebra",
            title = "Algebra: Linear Equations",
            levelNumber = 2,
            levelName = "Level 2: School Mathematics",
            category = "Algebra",
            difficulty = "Intermediate",
            introduction = "Algebra uses letters to represent unknown numbers. A linear equation maintains balance like a scale.",
            learningObjectives = listOf(
                "Isolate unknown variables using inverse operations",
                "Apply the distributive property: a(b + c) = ab + ac",
                "Verify solutions by substitution into original expressions"
            ),
            explanation = "Whatever operation is performed on the left-hand side (LHS) must be identically performed on the right-hand side (RHS) to preserve equality. Collect all variable terms on one side and constant terms on the other.",
            formulas = listOf("ax + b = c \u21D2 x = (c - b) / a"),
            examples = listOf(
                LessonExample(
                    problem = "Solve: 3(x - 4) + 2 = 17",
                    given = "Equation: 3(x - 4) + 2 = 17",
                    toFind = "Value of x",
                    formulaUsed = "Linear Equation Balancing",
                    steps = listOf(
                        "Distribute 3: 3x - 12 + 2 = 17",
                        "Combine constants on LHS: 3x - 10 = 17",
                        "Add 10 to both sides: 3x = 27",
                        "Divide both sides by 3: x = 9"
                    ),
                    solution = "x = 9",
                    explanation = "Substitute x = 9 back: 3(9 - 4) + 2 = 3(5) + 2 = 17. Validated."
                )
            ),
            practiceQuestions = listOf(
                LessonPractice(
                    question = "Solve for x: 5x - 7 = 3x + 11",
                    options = listOf("x = 7", "x = 9", "x = 18", "x = 4"),
                    correctIndex = 1,
                    explanation = "5x - 3x = 11 + 7 \u2192 2x = 18 \u2192 x = 9."
                )
            ),
            relatedLessons = listOf("l2_quadratic", "l3_differentiation")
        ),
        Lesson(
            id = "l2_quadratic",
            title = "Quadratic Equations",
            levelNumber = 2,
            levelName = "Level 2: School Mathematics",
            category = "Algebra",
            difficulty = "Advanced",
            introduction = "A quadratic equation is a second-order polynomial equation in a single variable.",
            learningObjectives = listOf(
                "Recognize standard form: ax\u00B2 + bx + c = 0",
                "Calculate the discriminant \u0394 = b\u00B2 - 4ac and determine nature of roots",
                "Solve via factoring and the quadratic formula"
            ),
            explanation = "If \u0394 > 0, there are two distinct real roots. If \u0394 = 0, there is exactly one repeated real root. If \u0394 < 0, there are two complex conjugate roots.",
            formulas = listOf(
                "x = (-b \u00B1 \u221A(b\u00B2 - 4ac)) / (2a)",
                "Sum of roots: x\u2081 + x\u2082 = -b/a",
                "Product of roots: x\u2081 \u00D7 x\u2082 = c/a"
            ),
            examples = listOf(
                LessonExample(
                    problem = "Solve: x\u00B2 - 5x + 6 = 0",
                    given = "a = 1, b = -5, c = 6",
                    toFind = "Roots x\u2081 and x\u2082",
                    formulaUsed = "Factoring & Quadratic Formula",
                    steps = listOf(
                        "Identify two numbers that multiply to 6 and add to -5: -2 and -3",
                        "Factor: (x - 2)(x - 3) = 0",
                        "Set each factor to zero: x - 2 = 0 or x - 3 = 0"
                    ),
                    solution = "x = 2 or x = 3",
                    explanation = "Check: 2\u00B2 - 5(2) + 6 = 4 - 10 + 6 = 0. Exactly verified."
                )
            ),
            practiceQuestions = listOf(
                LessonPractice(
                    question = "What is the discriminant of 2x\u00B2 - 4x + 2 = 0?",
                    options = listOf("0", "16", "-16", "8"),
                    correctIndex = 0,
                    explanation = "\u0394 = (-4)\u00B2 - 4(2)(2) = 16 - 16 = 0. One real repeated root."
                )
            ),
            relatedLessons = listOf("l2_geometry", "l3_differentiation")
        ),
        Lesson(
            id = "l2_geometry",
            title = "Geometry: Triangles, Angles & Circles",
            levelNumber = 2,
            levelName = "Level 2: School Mathematics",
            category = "Geometry",
            difficulty = "Intermediate",
            introduction = "Geometry investigates the properties, measurements, and relationships of points, lines, angles, surfaces, and solids.",
            learningObjectives = listOf(
                "Master triangle interior angle sum (180\u00B0)",
                "Apply the Pythagorean theorem in right-angled triangles",
                "Calculate perimeter and area of composite geometric shapes"
            ),
            explanation = "In any Euclidean triangle, the sum of interior angles is always 180 degrees. For right-angled triangles with legs a and b and hypotenuse c, a\u00B2 + b\u00B2 = c\u00B2. Circles have circumference 2\u03C0r and area \u03C0r\u00B2.",
            formulas = listOf(
                "a\u00B2 + b\u00B2 = c\u00B2 (Pythagoras)",
                "Area = (1/2) \u00D7 base \u00D7 height",
                "Circle Area = \u03C0r\u00B2, Circumference = 2\u03C0r"
            ),
            examples = listOf(
                LessonExample(
                    problem = "A right triangle has legs of length 6 cm and 8 cm. Find hypotenuse and area.",
                    given = "Legs a = 6 cm, b = 8 cm",
                    toFind = "Hypotenuse c and Area",
                    formulaUsed = "c = \u221A(a\u00B2 + b\u00B2), Area = 0.5 \u00D7 a \u00D7 b",
                    steps = listOf(
                        "c\u00B2 = 6\u00B2 + 8\u00B2 = 36 + 64 = 100",
                        "c = \u221A100 = 10 cm",
                        "Area = (1/2) \u00D7 6 \u00D7 8 = 24 cm\u00B2"
                    ),
                    solution = "Hypotenuse = 10 cm, Area = 24 cm\u00B2",
                    explanation = "This is a standard 3-4-5 Pythagorean triple scaled by 2."
                )
            ),
            practiceQuestions = listOf(
                LessonPractice(
                    question = "If two angles of a triangle are 45\u00B0 and 65\u00B0, what is the third angle?",
                    options = listOf("70\u00B0", "80\u00B0", "60\u00B0", "90\u00B0"),
                    correctIndex = 0,
                    explanation = "180\u00B0 - (45\u00B0 + 65\u00B0) = 180\u00B0 - 110\u00B0 = 70\u00B0."
                )
            ),
            relatedLessons = listOf("l3_trigonometry", "l4_advanced_geometry")
        ),

        // LEVEL 3: ADVANCED MATHEMATICS
        Lesson(
            id = "l3_trigonometry",
            title = "Trigonometry & Identities",
            levelNumber = 3,
            levelName = "Level 3: Advanced Mathematics",
            category = "Trigonometry",
            difficulty = "Advanced",
            introduction = "Trigonometry relates the angles and side lengths of triangles, foundational to wave motion, physics, and engineering.",
            learningObjectives = listOf(
                "Understand sine, cosine, tangent from unit circle coordinates",
                "Master Pythagorean identity: sin\u00B2\u03B8 + cos\u00B2\u03B8 = 1",
                "Apply Law of Sines and Law of Cosines to general triangles"
            ),
            explanation = "On a unit circle of radius 1, any point P(\u03B8) has coordinates (cos \u03B8, sin \u03B8). Tangent is the ratio sin \u03B8 / cos \u03B8. For non-right triangles, Law of Cosines states c\u00B2 = a\u00B2 + b\u00B2 - 2ab cos(C).",
            formulas = listOf(
                "sin\u00B2\u03B8 + cos\u00B2\u03B8 = 1",
                "Law of Sines: a / sin(A) = b / sin(B) = c / sin(C)",
                "Law of Cosines: c\u00B2 = a\u00B2 + b\u00B2 - 2ab cos(C)"
            ),
            examples = listOf(
                LessonExample(
                    problem = "If sin(\u03B8) = 3/5 in the first quadrant, find cos(\u03B8) and tan(\u03B8).",
                    given = "sin(\u03B8) = 3/5, 0 < \u03B8 < \u03C0/2",
                    toFind = "cos(\u03B8) and tan(\u03B8)",
                    formulaUsed = "cos\u00B2\u03B8 = 1 - sin\u00B2\u03B8, tan\u03B8 = sin\u03B8 / cos\u03B8",
                    steps = listOf(
                        "cos\u00B2\u03B8 = 1 - (3/5)\u00B2 = 1 - 9/25 = 16/25",
                        "cos(\u03B8) = \u221A(16/25) = 4/5 (positive in Q1)",
                        "tan(\u03B8) = (3/5) / (4/5) = 3/4"
                    ),
                    solution = "cos(\u03B8) = 4/5, tan(\u03B8) = 3/4",
                    explanation = "Follows the fundamental 3-4-5 right triangle trigonometric ratios."
                )
            ),
            practiceQuestions = listOf(
                LessonPractice(
                    question = "What is the exact value of sin(30\u00B0) + cos(60\u00B0)?",
                    options = listOf("1", "\u221A3/2", "1/2", "\u221A2"),
                    correctIndex = 0,
                    explanation = "sin(30\u00B0) = 1/2 and cos(60\u00B0) = 1/2. 1/2 + 1/2 = 1."
                )
            ),
            relatedLessons = listOf("l3_differentiation", "l3_integration")
        ),
        Lesson(
            id = "l3_differentiation",
            title = "Calculus: Differentiation",
            levelNumber = 3,
            levelName = "Level 3: Advanced Mathematics",
            category = "Calculus",
            difficulty = "Advanced",
            introduction = "Differentiation measures instantaneous rate of change, representing the slope of a curve at any specific point.",
            learningObjectives = listOf(
                "Apply the Power Rule: d/dx(x^n) = n \u00D7 x^(n-1)",
                "Master Product, Quotient, and Chain Rules",
                "Find local maxima, minima, and points of inflection"
            ),
            explanation = "The derivative f'(x) = lim_{h \u2192 0} [f(x + h) - f(x)] / h. Critical points occur where f'(x) = 0 or undefined. The second derivative f''(x) reveals concavity.",
            formulas = listOf(
                "d/dx [x^n] = n \u00D7 x^(n-1)",
                "Product Rule: (uv)' = u'v + uv'",
                "Quotient Rule: (u/v)' = (u'v - uv') / v\u00B2",
                "Chain Rule: d/dx [f(g(x))] = f'(g(x)) \u00D7 g'(x)"
            ),
            examples = listOf(
                LessonExample(
                    problem = "Find the derivative of f(x) = 4x\u00B3 - 5x\u00B2 + 7x - 9.",
                    given = "f(x) = 4x\u00B3 - 5x\u00B2 + 7x - 9",
                    toFind = "f'(x)",
                    formulaUsed = "Power Rule & Linearity of Derivatives",
                    steps = listOf(
                        "d/dx (4x\u00B3) = 4 \u00D7 3x\u00B2 = 12x\u00B2",
                        "d/dx (-5x\u00B2) = -5 \u00D7 2x = -10x",
                        "d/dx (7x) = 7 \u00D7 1 = 7",
                        "d/dx (-9) = 0"
                    ),
                    solution = "f'(x) = 12x\u00B2 - 10x + 7",
                    explanation = "Constants differentiate to 0, powers decrement by 1."
                )
            ),
            practiceQuestions = listOf(
                LessonPractice(
                    question = "What is the derivative of f(x) = sin(2x)?",
                    options = listOf("2 cos(2x)", "cos(2x)", "-2 cos(2x)", "2 sin(2x)"),
                    correctIndex = 0,
                    explanation = "Chain rule: derivative of sin(u) is cos(u) \u00D7 u'. Here u = 2x, u' = 2, so 2 cos(2x)."
                )
            ),
            relatedLessons = listOf("l3_integration", "l4_olympiad")
        ),
        Lesson(
            id = "l3_integration",
            title = "Calculus: Integration",
            levelNumber = 3,
            levelName = "Level 3: Advanced Mathematics",
            category = "Calculus",
            difficulty = "Advanced",
            introduction = "Integration represents accumulation, enabling computation of areas beneath curves, volumes, and displacement.",
            learningObjectives = listOf(
                "Apply the Fundamental Theorem of Calculus",
                "Calculate indefinite integrals using the reverse power rule",
                "Perform integration by substitution (u-substitution)"
            ),
            explanation = "Indefinite integration is the anti-derivative operation. Always append the constant of integration + C for indefinite integrals. Definite integrals \u222B_a^b f(x) dx evaluate to F(b) - F(a).",
            formulas = listOf(
                "\u222B x^n dx = (x^(n+1)) / (n + 1) + C, for n \u2260 -1",
                "\u222B (1/x) dx = ln|x| + C",
                "\u222B_a^b f(x) dx = F(b) - F(a)"
            ),
            examples = listOf(
                LessonExample(
                    problem = "Evaluate the definite integral \u222B_0^3 (2x + 1) dx.",
                    given = "f(x) = 2x + 1 from a = 0 to b = 3",
                    toFind = "Area under curve",
                    formulaUsed = "F(x) = x\u00B2 + x, evaluate F(3) - F(0)",
                    steps = listOf(
                        "Anti-derivative: \u222B 2x dx = x\u00B2, \u222B 1 dx = x \u2192 F(x) = x\u00B2 + x",
                        "Evaluate upper bound: F(3) = 3\u00B2 + 3 = 9 + 3 = 12",
                        "Evaluate lower bound: F(0) = 0\u00B2 + 0 = 0",
                        "Difference: 12 - 0 = 12"
                    ),
                    solution = "12",
                    explanation = "Geometric verification: Trapezoid with height 3 and parallel bases 1 and 7 has area (1 + 7)/2 \u00D7 3 = 12."
                )
            ),
            practiceQuestions = listOf(
                LessonPractice(
                    question = "Evaluate \u222B 3x\u00B2 dx",
                    options = listOf("x\u00B3 + C", "6x + C", "3x\u00B3 + C", "x\u00B3/3 + C"),
                    correctIndex = 0,
                    explanation = "3 \u00D7 (x\u00B3 / 3) + C = x\u00B3 + C."
                )
            ),
            relatedLessons = listOf("l3_differentiation", "l4_jee_prep")
        ),

        // LEVEL 4: COMPETITIVE MATHEMATICS
        Lesson(
            id = "l4_jee_prep",
            title = "JEE Mathematics: Matrices & Vectors",
            levelNumber = 4,
            levelName = "Level 4: Competitive Mathematics",
            category = "Linear Algebra",
            difficulty = "Olympiad",
            introduction = "Matrices and vectors form the mathematical bedrock of competitive engineering exams and multi-dimensional analysis.",
            learningObjectives = listOf(
                "Compute matrix determinants and inverses",
                "Perform vector dot products (\u22C5) and cross products (\u00D7)",
                "Solve systems of equations using Cramer's rule"
            ),
            explanation = "For 2\u00D72 matrix [[a,b],[c,d]], determinant det(A) = ad - bc. Dot product a \u22C5 b = |a||b| cos(\u03B8) measures directional projection. Cross product a \u00D7 b yields a perpendicular vector whose magnitude |a||b| sin(\u03B8) equals the area of the spanned parallelogram.",
            formulas = listOf(
                "det(A) = ad - bc",
                "a \u22C5 b = a_x b_x + a_y b_y + a_z b_z",
                "|a \u00D7 b| = |a||b| sin(\u03B8)"
            ),
            examples = listOf(
                LessonExample(
                    problem = "Find determinant of matrix A = [[3, 5], [2, 7]] and determine if inverse exists.",
                    given = "Matrix A = [[3, 5], [2, 7]]",
                    toFind = "det(A) and invertibility",
                    formulaUsed = "det(A) = ad - bc",
                    steps = listOf(
                        "a = 3, b = 5, c = 2, d = 7",
                        "ad = 3 \u00D7 7 = 21",
                        "bc = 5 \u00D7 2 = 10",
                        "det(A) = 21 - 10 = 11"
                    ),
                    solution = "det(A) = 11. Since det(A) \u2260 0, matrix A is non-singular and invertible.",
                    explanation = "A non-zero determinant guarantees unique solutions to linear systems."
                )
            ),
            practiceQuestions = listOf(
                LessonPractice(
                    question = "If two non-zero vectors have dot product 0, what is the angle between them?",
                    options = listOf("90\u00B0 (perpendicular)", "0\u00B0 (parallel)", "180\u00B0", "45\u00B0"),
                    correctIndex = 0,
                    explanation = "a \u22C5 b = |a||b| cos(\u03B8) = 0 \u21D2 cos(\u03B8) = 0 \u21D2 \u03B8 = 90\u00B0."
                )
            ),
            relatedLessons = listOf("l4_olympiad", "l3_integration")
        ),
        Lesson(
            id = "l4_olympiad",
            title = "Math Olympiad: Number Theory & Combinatorics",
            levelNumber = 4,
            levelName = "Level 4: Competitive Mathematics",
            category = "Olympiad Math",
            difficulty = "Olympiad",
            introduction = "Olympiad mathematics emphasizes non-routine problem solving, modular arithmetic, prime factorizations, and combinatorial counting.",
            learningObjectives = listOf(
                "Apply modular arithmetic congruence: a \u2261 b (mod m)",
                "Use Fermat's Little Theorem: a^(p-1) \u2261 1 (mod p)",
                "Master Pigeonhole Principle and Inclusion-Exclusion"
            ),
            explanation = "Modular arithmetic computes remainders. If a - b is a multiple of m, we write a \u2261 b (mod m). The Pigeonhole Principle guarantees that if n items are distributed into m containers where n > m, at least one container holds at least two items.",
            formulas = listOf(
                "Fermat's Little Theorem: a^(p-1) \u2261 1 (mod p) for prime p",
                "Permutations: P(n, r) = n! / (n - r)!",
                "Combinations: C(n, r) = n! / (r!(n - r)!)"
            ),
            examples = listOf(
                LessonExample(
                    problem = "Find the remainder when 3^100 is divided by 7.",
                    given = "Base = 3, Exponent = 100, Modulus = 7 (prime)",
                    toFind = "3^100 mod 7",
                    formulaUsed = "Fermat's Little Theorem: 3^(7-1) = 3^6 \u2261 1 (mod 7)",
                    steps = listOf(
                        "Since 7 is prime and gcd(3, 7) = 1, 3^6 \u2261 1 (mod 7)",
                        "Express 100 in terms of multiples of 6: 100 = 6 \u00D7 16 + 4",
                        "3^100 = (3^6)^16 \u00D7 3^4 \u2261 (1)^16 \u00D7 3^4 \u2261 3^4 (mod 7)",
                        "3^4 = 81",
                        "81 \u00F7 7 = 11 with remainder 4 (since 7 \u00D7 11 = 77, 81 - 77 = 4)"
                    ),
                    solution = "Remainder is 4",
                    explanation = "Using FLT reduces astronomical powers into small, hand-computable remainders."
                )
            ),
            practiceQuestions = listOf(
                LessonPractice(
                    question = "How many ways can 3 students be chosen from a group of 8?",
                    options = listOf("56", "336", "24", "48"),
                    correctIndex = 0,
                    explanation = "C(8, 3) = (8 \u00D7 7 \u00D7 6) / (3 \u00D7 2 \u00D7 1) = 56."
                )
            ),
            relatedLessons = listOf("l4_jee_prep", "l2_algebra")
        )
    )

    val mathTricks: List<MathTrick> = listOf(
        MathTrick(
            id = "trick_mul_11",
            title = "Instant Multiplication by 11",
            category = "Multiplication",
            shortDescription = "Multiply any 2-digit number by 11 in less than 2 seconds.",
            explanation = "To multiply a two-digit number by 11, separate the two digits and insert the sum of the digits between them. If the sum is 10 or greater, carry 1 to the left digit.",
            steps = listOf(
                "Step 1: Write down the first digit as the hundreds place.",
                "Step 2: Add the first and second digits together (tens place).",
                "Step 3: Write the second digit as the units place.",
                "Step 4: If step 2 sum \u2265 10, carry 1 over to the hundreds digit."
            ),
            examples = listOf(
                TrickExample("35 \u00D7 11", "3 _ 5 \u2192 3 + 5 = 8 \u2192 385", "385"),
                TrickExample("42 \u00D7 11", "4 _ 2 \u2192 4 + 2 = 6 \u2192 462", "462"),
                TrickExample("78 \u00D7 11", "7 _ 8 \u2192 7 + 8 = 15 \u2192 (7 + 1) 5 8 \u2192 858", "858")
            ),
            testQuestion = "What is 63 \u00D7 11?",
            testAnswer = "693 (6 + 3 = 9)"
        ),
        MathTrick(
            id = "trick_mul_5_25_50",
            title = "Multiplying by 5, 25, and 50",
            category = "Multiplication",
            shortDescription = "Turn difficult multiplication into instant division by 2, 4, or 2.",
            explanation = "Multiplying by 5 is the same as multiplying by 10/2 (halve the number, then multiply by 10). Multiplying by 25 is multiplying by 100/4 (divide by 4, append two zeros). Multiplying by 50 is dividing by 2 and multiplying by 100.",
            steps = listOf(
                "For \u00D7 5: Halve the number, then multiply by 10 (or append 0).",
                "For \u00D7 25: Divide the number by 4, then multiply by 100.",
                "For \u00D7 50: Halve the number, then multiply by 100."
            ),
            examples = listOf(
                TrickExample("48 \u00D7 5", "48 \u00F7 2 = 24 \u2192 24 \u00D7 10 = 240", "240"),
                TrickExample("36 \u00D7 25", "36 \u00F7 4 = 9 \u2192 9 \u00D7 100 = 900", "900"),
                TrickExample("64 \u00D7 50", "64 \u00F7 2 = 32 \u2192 32 \u00D7 100 = 3200", "3200"),
                TrickExample("84 \u00D7 25", "84 \u00F7 4 = 21 \u2192 21 \u00D7 100 = 2100", "2100")
            ),
            testQuestion = "What is 72 \u00D7 25?",
            testAnswer = "1800 (72 \u00F7 4 = 18, 18 \u00D7 100 = 1800)"
        ),
        MathTrick(
            id = "trick_mul_9_99_999",
            title = "Multiplying by 9, 99, and 999",
            category = "Multiplication",
            shortDescription = "Multiply by round base 10, 100, or 1000 and subtract once.",
            explanation = "Because 9 = (10 - 1), 99 = (100 - 1), and 999 = (1000 - 1), N \u00D7 9 = 10N - N, and N \u00D7 99 = 100N - N. Subtracting the original number from its base multiple takes just 2 seconds mentally.",
            steps = listOf(
                "Step 1: Multiply by the next round power of 10 (add 1, 2, or 3 zeros).",
                "Step 2: Subtract the original number from that round total."
            ),
            examples = listOf(
                TrickExample("47 \u00D7 9", "470 - 47 \u2192 470 - 40 - 7 = 423", "423"),
                TrickExample("68 \u00D7 99", "6800 - 68 \u2192 6800 - 70 + 2 = 6732", "6732"),
                TrickExample("15 \u00D7 999", "15000 - 15 = 14985", "14985")
            ),
            testQuestion = "What is 54 \u00D7 99?",
            testAnswer = "5346 (5400 - 54 = 5346)"
        ),
        MathTrick(
            id = "trick_mul_12_15",
            title = "Multiplying by 12 and 15",
            category = "Multiplication",
            shortDescription = "Multiply by 10 and add 20% or 50% of the result.",
            explanation = "N \u00D7 12 = 10N + 2N (multiply by 10 and add double the number). N \u00D7 15 = 10N + 5N (multiply by 10, then add half of that value).",
            steps = listOf(
                "For \u00D7 12: Calculate 10 \u00D7 N, then add 2 \u00D7 N.",
                "For \u00D7 15: Calculate 10 \u00D7 N, find half of it (5N), and add them together."
            ),
            examples = listOf(
                TrickExample("34 \u00D7 12", "340 + (2 \u00D7 34) = 340 + 68 = 408", "408"),
                TrickExample("46 \u00D7 15", "460 + (half of 460 = 230) = 460 + 230 = 690", "690"),
                TrickExample("82 \u00D7 15", "820 + (half of 820 = 410) = 820 + 410 = 1230", "1230")
            ),
            testQuestion = "What is 28 \u00D7 15?",
            testAnswer = "420 (280 + 140 = 420)"
        ),
        MathTrick(
            id = "trick_same_tens_sum_10",
            title = "Multiply When Tens Match & Units Add to 10",
            category = "Vedic Math",
            shortDescription = "Multiply pairs like 43 \u00D7 47 or 72 \u00D7 78 in 2 seconds.",
            explanation = "Vedic Sutra 'Ekadhikena Purvena' (By one more than the previous). When tens digits are identical (t) and units sum to 10, the left digits are t \u00D7 (t + 1) and the right digits are u1 \u00D7 u2 (always 2 digits).",
            steps = listOf(
                "Step 1: Confirm tens digits are the same and units add to 10.",
                "Step 2: Multiply tens digit t by (t + 1) for the front digits.",
                "Step 3: Multiply the two unit digits together for the last 2 digits."
            ),
            examples = listOf(
                TrickExample("43 \u00D7 47", "4 \u00D7 (4 + 1) = 20; 3 \u00D7 7 = 21 \u2192 2021", "2021"),
                TrickExample("72 \u00D7 78", "7 \u00D7 8 = 56; 2 \u00D7 8 = 16 \u2192 5616", "5616"),
                TrickExample("91 \u00D7 99", "9 \u00D7 10 = 90; 1 \u00D7 9 = 09 \u2192 9009", "9009")
            ),
            testQuestion = "What is 64 \u00D7 66?",
            testAnswer = "4224 (6 \u00D7 7 = 42, 4 \u00D7 6 = 24)"
        ),
        MathTrick(
            id = "trick_near_100",
            title = "Multiplying Numbers Near 100",
            category = "Vedic Math",
            shortDescription = "Multiply numbers like 96 \u00D7 97 or 104 \u00D7 107 in seconds.",
            explanation = "Using base 100 algebraic identities (100 + a)(100 + b) = 100(100 + a + b) + ab. Works for numbers both slightly below 100 (deficits) and slightly above 100 (surpluses).",
            steps = listOf(
                "Step 1: Find the difference from 100 for each number.",
                "Step 2: Cross-add (or cross-subtract) the difference to the other number.",
                "Step 3: Multiply the two differences for the last 2 digits."
            ),
            examples = listOf(
                TrickExample("96 \u00D7 97", "Deficits: -4 and -3 \u2192 96 - 3 = 93; (-4) \u00D7 (-3) = 12 \u2192 9312", "9312"),
                TrickExample("104 \u00D7 107", "Surpluses: +4 and +7 \u2192 104 + 7 = 111; 4 \u00D7 7 = 28 \u2192 11128", "11128"),
                TrickExample("95 \u00D7 98", "Deficits: -5 and -2 \u2192 95 - 2 = 93; (-5) \u00D7 (-2) = 10 \u2192 9310", "9310")
            ),
            testQuestion = "What is 103 \u00D7 108?",
            testAnswer = "11124 (103 + 8 = 111, 3 \u00D7 8 = 24)"
        ),
        MathTrick(
            id = "trick_criss_cross_2x2",
            title = "2-Digit Criss-Cross Multiplication",
            category = "Vedic Math",
            shortDescription = "Multiply ANY two 2-digit numbers mentally in 3 simple steps.",
            explanation = "Vedic Sutra 'Urdhva-Tiryakbhyam' (Vertically and Crosswise). For (a b) \u00D7 (c d): multiply vertically on the right, cross-multiply in the middle, and vertically on the left.",
            steps = listOf(
                "Step 1 (Right): Multiply unit digits (b \u00D7 d), write units, carry tens.",
                "Step 2 (Cross): Cross-multiply and sum (a \u00D7 d + b \u00D7 c) + carry, write units, carry tens.",
                "Step 3 (Left): Multiply tens digits (a \u00D7 c) + carry."
            ),
            examples = listOf(
                TrickExample("23 \u00D7 14", "3\u00D74=12 (carry 1); 2\u00D74 + 3\u00D71 + 1 = 12 (carry 1); 2\u00D71 + 1 = 3 \u2192 322", "322"),
                TrickExample("31 \u00D7 23", "1\u00D73=3; 3\u00D73 + 1\u00D72 = 11 (carry 1); 3\u00D72 + 1 = 7 \u2192 713", "713"),
                TrickExample("42 \u00D7 31", "2\u00D71=2; 4\u00D71 + 2\u00D73 = 10 (carry 1); 4\u00D73 + 1 = 13 \u2192 1302", "1302")
            ),
            testQuestion = "What is 21 \u00D7 32?",
            testAnswer = "672 (1\u00D72=2, 2\u00D72 + 1\u00D73 = 7, 2\u00D73 = 6)"
        ),
        MathTrick(
            id = "trick_div_5",
            title = "Instant Division by 5",
            category = "Division",
            shortDescription = "Double the number and shift the decimal one digit left.",
            explanation = "Dividing by 5 is mathematically identical to dividing by (10/2) = multiplying by 2 then dividing by 10. Doubling any number is far easier and faster in mental arithmetic than dividing by 5!",
            steps = listOf(
                "Step 1: Multiply the number by 2 (double every digit).",
                "Step 2: Move the decimal point one place to the left (divide by 10)."
            ),
            examples = listOf(
                TrickExample("340 \u00F7 5", "Double 340 = 680 \u2192 Shift decimal: 68", "68"),
                TrickExample("143 \u00F7 5", "Double 143 = 286 \u2192 Shift decimal: 28.6", "28.6"),
                TrickExample("412 \u00F7 5", "Double 412 = 824 \u2192 Shift decimal: 82.4", "82.4"),
                TrickExample("79 \u00F7 5", "Double 79 = 158 \u2192 Shift decimal: 15.8", "15.8")
            ),
            testQuestion = "What is 265 \u00F7 5?",
            testAnswer = "53 (Double 265 = 530, shift decimal = 53)"
        ),
        MathTrick(
            id = "trick_div_25_50",
            title = "Instant Division by 25 and 50",
            category = "Division",
            shortDescription = "Multiply by 4 or 2, then shift the decimal two places left.",
            explanation = "Because N \u00F7 25 = (N \u00D7 4) \u00F7 100, and N \u00F7 50 = (N \u00D7 2) \u00F7 100, you can replace long division with easy doubling or quadrupling followed by shifting two decimal places.",
            steps = listOf(
                "For \u00F7 25: Multiply by 4, then move decimal two places left.",
                "For \u00F7 50: Multiply by 2, then move decimal two places left."
            ),
            examples = listOf(
                TrickExample("350 \u00F7 50", "350 \u00D7 2 = 700 \u2192 Shift 2 places: 7", "7"),
                TrickExample("650 \u00F7 25", "650 \u00D7 4 = 2600 \u2192 Shift 2 places: 26", "26"),
                TrickExample("120 \u00F7 25", "120 \u00D7 4 = 480 \u2192 Shift 2 places: 4.8", "4.8")
            ),
            testQuestion = "What is 750 \u00F7 25?",
            testAnswer = "30 (750 \u00D7 4 = 3000, shift 2 places = 30)"
        ),
        MathTrick(
            id = "trick_divisibility_rules",
            title = "Master Mental Divisibility Rules",
            category = "Division",
            shortDescription = "Test if any number divides by 3, 4, 6, 8, 9, or 11 in 3 seconds.",
            explanation = "Divisibility tests reveal exact factorability without ever performing long division, saving huge amounts of time on homework and exams.",
            steps = listOf(
                "Divisible by 3: Sum of all digits is a multiple of 3.",
                "Divisible by 4: The number formed by the last two digits is divisible by 4.",
                "Divisible by 6: Number is EVEN and digits sum to a multiple of 3.",
                "Divisible by 8: The number formed by the last three digits is divisible by 8.",
                "Divisible by 9: Sum of all digits is a multiple of 9.",
                "Divisible by 11: Alternating sum of digits (odd positions minus even positions) is 0 or multiple of 11."
            ),
            examples = listOf(
                TrickExample("5,472 \u00F7 4", "Last two digits are 72 \u2192 72 \u00F7 4 = 18 \u2192 Divisible!", "Yes"),
                TrickExample("7,524 \u00F7 9", "7 + 5 + 2 + 4 = 18 (18 \u00F7 9 = 2) \u2192 Divisible!", "Yes"),
                TrickExample("2,816 \u00F7 11", "(2 + 1) - (8 + 6) = 3 - 14 = -11 (multiple of 11) \u2192 Divisible!", "Yes")
            ),
            testQuestion = "Is 4,932 divisible by 9?",
            testAnswer = "Yes (4 + 9 + 3 + 2 = 18, which is divisible by 9)"
        ),
        MathTrick(
            id = "trick_percent_swap",
            title = "The Percentage Reversibility Trick",
            category = "Percentages",
            shortDescription = "Calculate x% of y by calculating y% of x instead.",
            explanation = "Because multiplication is commutative, x% of y = (x \u00D7 y)/100 = (y \u00D7 x)/100 = y% of x. When x is an awkward number like 16, but y is 50, reversing it makes the mental calculation trivial!",
            steps = listOf(
                "Step 1: Identify that x% of y is identical to y% of x.",
                "Step 2: Swap the percentage sign to the friendlier number.",
                "Step 3: Calculate the friendly percentage instantly."
            ),
            examples = listOf(
                TrickExample("16% of 50", "Swap: 50% of 16 \u2192 Half of 16 = 8", "8"),
                TrickExample("18% of 25", "Swap: 25% of 18 \u2192 18 \u00F7 4 = 4.5", "4.5"),
                TrickExample("72% of 75", "Swap: 75% of 72 \u2192 (3/4) \u00D7 72 = 3 \u00D7 18 = 54", "54"),
                TrickExample("84% of 50", "Swap: 50% of 84 \u2192 Half of 84 = 42", "42")
            ),
            testQuestion = "What is 16% of 25?",
            testAnswer = "4 (25% of 16 = 16 \u00F7 4 = 4)"
        ),
        MathTrick(
            id = "trick_percent_breakdown",
            title = "10% + 5% + 1% Percentage Breakdown",
            category = "Percentages",
            shortDescription = "Calculate tips and complex percentages (15%, 25%, 35%, 18%) in your head.",
            explanation = "10% is found by shifting decimal 1 place left. 5% is half of 10%. 1% is shifting decimal 2 places left. Any percentage can be built from these intuitive mental building blocks!",
            steps = listOf(
                "10% of N = N \u00F7 10 (shift decimal 1 left).",
                "5% of N = Half of (10% of N).",
                "1% of N = N \u00F7 100 (shift decimal 2 left).",
                "Add or subtract building blocks to achieve the target percentage."
            ),
            examples = listOf(
                TrickExample("15% of $80", "10% is $8, 5% is $4 \u2192 $8 + $4 = $12", "12"),
                TrickExample("35% of $60", "30% is (3 \u00D7 6 = 18) + 5% is 3 \u2192 18 + 3 = 21", "21"),
                TrickExample("18% of $50", "20% is 10, minus 2% (2 \u00D7 0.5 = 1) \u2192 10 - 1 = 9", "9")
            ),
            testQuestion = "What is 15% of $120?",
            testAnswer = "18 (10% = 12, 5% = 6, 12 + 6 = 18)"
        ),
        MathTrick(
            id = "trick_square_5",
            title = "Squaring Numbers Ending in 5",
            category = "Squares & Roots",
            shortDescription = "Square numbers like 25, 45, 75, 115 instantly in your head.",
            explanation = "Any number ending in 5, written as (10n + 5), has square (10n + 5)\u00B2 = 100n(n + 1) + 25. Therefore, the last two digits are ALWAYS 25, and the preceding digits are n \u00D7 (n + 1).",
            steps = listOf(
                "Step 1: Take the digits before the 5 (let this be n).",
                "Step 2: Multiply n by (n + 1).",
                "Step 3: Append '25' to the end."
            ),
            examples = listOf(
                TrickExample("35\u00B2", "3 \u00D7 4 = 12, append 25 \u2192 1225", "1225"),
                TrickExample("65\u00B2", "6 \u00D7 7 = 42, append 25 \u2192 4225", "4225"),
                TrickExample("95\u00B2", "9 \u00D7 10 = 90, append 25 \u2192 9025", "9025"),
                TrickExample("115\u00B2", "11 \u00D7 12 = 132, append 25 \u2192 13225", "13225")
            ),
            testQuestion = "What is 75\u00B2?",
            testAnswer = "5625 (7 \u00D7 8 = 56, append 25)"
        ),
        MathTrick(
            id = "trick_square_near_50",
            title = "Squaring Numbers Near 50 (40 to 60)",
            category = "Squares & Roots",
            shortDescription = "Square numbers from 41 to 59 in your head in under 3 seconds.",
            explanation = "Let distance from 50 be d = (N - 50). Using algebra: N\u00B2 = (50 + d)\u00B2 = 2500 + 100d + d\u00B2 = 100(25 + d) + d\u00B2. The first two digits are (25 + d), and the last two digits are d\u00B2.",
            steps = listOf(
                "Step 1: Find distance d from 50 (positive if > 50, negative if < 50).",
                "Step 2: First part = 25 + d.",
                "Step 3: Last part = d\u00B2 (formatted as 2 digits, e.g. 3\u00B2 = 09)."
            ),
            examples = listOf(
                TrickExample("53\u00B2", "d = +3 \u2192 25 + 3 = 28; 3\u00B2 = 09 \u2192 2809", "2809"),
                TrickExample("56\u00B2", "d = +6 \u2192 25 + 6 = 31; 6\u00B2 = 36 \u2192 3136", "3136"),
                TrickExample("47\u00B2", "d = -3 \u2192 25 - 3 = 22; (-3)\u00B2 = 09 \u2192 2209", "2209"),
                TrickExample("44\u00B2", "d = -6 \u2192 25 - 6 = 19; (-6)\u00B2 = 36 \u2192 1936", "1936")
            ),
            testQuestion = "What is 54\u00B2?",
            testAnswer = "2916 (d = +4; 25 + 4 = 29, 4\u00B2 = 16)"
        ),
        MathTrick(
            id = "trick_square_any_2digit",
            title = "Square ANY 2-Digit Number (Base Shift)",
            category = "Squares & Roots",
            shortDescription = "Use (N - d)(N + d) + d\u00B2 to round to the nearest multiple of 10.",
            explanation = "Algebraic identity N\u00B2 = (N - d)(N + d) + d\u00B2. By picking d so that (N - d) or (N + d) is a round multiple of 10, the multiplication becomes effortless single-digit arithmetic.",
            steps = listOf(
                "Step 1: Choose d to round N to the nearest multiple of 10.",
                "Step 2: Multiply (N - d) by (N + d).",
                "Step 3: Add d\u00B2 to the product."
            ),
            examples = listOf(
                TrickExample("42\u00B2", "d = 2 \u2192 (40 \u00D7 44) + 2\u00B2 = 1760 + 4 = 1764", "1764"),
                TrickExample("68\u00B2", "d = 2 \u2192 (70 \u00D7 66) + 2\u00B2 = 4620 + 4 = 4624", "4624"),
                TrickExample("31\u00B2", "d = 1 \u2192 (30 \u00D7 32) + 1\u00B2 = 960 + 1 = 961", "961")
            ),
            testQuestion = "What is 32\u00B2?",
            testAnswer = "1024 (d = 2 \u2192 30 \u00D7 34 + 4 = 1020 + 4 = 1024)"
        ),
        MathTrick(
            id = "trick_mental_sqrt",
            title = "Mental Square Roots of Perfect Squares",
            category = "Squares & Roots",
            shortDescription = "Find square roots of 3- and 4-digit perfect squares in 3 seconds.",
            explanation = "The units digit restricts the root's unit digit: ending in 1 \u2192 1 or 9; 4 \u2192 2 or 8; 5 \u2192 5; 6 \u2192 4 or 6; 9 \u2192 3 or 7. Tens digit T is found from the highest square \u2264 the first digits.",
            steps = listOf(
                "Step 1: Look at the last digit to find two candidate unit digits.",
                "Step 2: Ignore last 2 digits; find the largest square \u2264 remaining number for tens digit T.",
                "Step 3: Compare remaining number to T \u00D7 (T + 1) to choose smaller or larger candidate."
            ),
            examples = listOf(
                TrickExample("\u221A1764", "Ends in 4 (2 or 8). 17 is between 4\u00B2 and 5\u00B2 (Tens=4). 4 \u00D7 5 = 20. 17 < 20 \u2192 pick 2 \u2192 42", "42"),
                TrickExample("\u221A3136", "Ends in 6 (4 or 6). 31 is between 5\u00B2 and 6\u00B2 (Tens=5). 5 \u00D7 6 = 30. 31 > 30 \u2192 pick 6 \u2192 56", "56"),
                TrickExample("\u221A7921", "Ends in 1 (1 or 9). 79 is between 8\u00B2 and 9\u00B2 (Tens=8). 8 \u00D7 9 = 72. 79 > 72 \u2192 pick 9 \u2192 89", "89")
            ),
            testQuestion = "What is \u221A2209?",
            testAnswer = "47 (Ends in 9 \u2192 3 or 7; 22 is between 4\u00B2 and 5\u00B2 \u2192 Tens 4; 4 \u00D7 5 = 20; 22 > 20 \u2192 47)"
        ),
        MathTrick(
            id = "trick_mental_cbrt",
            title = "2-Second Cube Roots of Perfect Cubes",
            category = "Squares & Roots",
            shortDescription = "Find cube roots of numbers up to 1,000,000 in your head.",
            explanation = "Every digit 0 to 9 has a 100% UNIQUE ending digit when cubed! (1\u00B3=1, 2\u00B3=8, 3\u00B3=7, 4\u00B3=4, 5\u00B3=5, 6\u00B3=6, 7\u00B3=3, 8\u00B3=2, 9\u00B3=9, 0\u00B3=0). Notice 2 and 8 swap, 3 and 7 swap, all others keep their digit!",
            steps = listOf(
                "Step 1: Look at the last digit: 2\u21948, 3\u21947, all others stay identical. This gives the units digit.",
                "Step 2: Ignore the last 3 digits. Find the largest cube \u2264 the remaining number for the tens digit."
            ),
            examples = listOf(
                TrickExample("\u00B3\u221A175,616", "Ends in 6 \u2192 Unit digit is 6. Remaining 175 is between 5\u00B3 (125) and 6\u00B3 (216) \u2192 Tens 5 \u2192 56", "56"),
                TrickExample("\u00B3\u221A314,432", "Ends in 2 \u2192 Unit digit is 8 (2\u21948). Remaining 314 is between 6\u00B3 (216) and 7\u00B3 (343) \u2192 Tens 6 \u2192 68", "68"),
                TrickExample("\u00B3\u221A50,653", "Ends in 3 \u2192 Unit digit is 7 (3\u21947). Remaining 50 is between 3\u00B3 (27) and 4\u00B3 (64) \u2192 Tens 3 \u2192 37", "37")
            ),
            testQuestion = "What is the cube root of 91,125?",
            testAnswer = "45 (Ends in 5 \u2192 Unit 5; 91 is between 4\u00B3=64 and 5\u00B3=125 \u2192 Tens 4 \u2192 45)"
        ),
        MathTrick(
            id = "trick_fraction_butterfly",
            title = "The Butterfly Method for Fractions",
            category = "Fractions",
            shortDescription = "Add and subtract any two fractions without finding a common denominator.",
            explanation = "Cross-multiply the wings of the butterfly to calculate the numerator directly: a/b \u00B1 c/d = (a\u00D7d \u00B1 b\u00D7c) / (b\u00D7d).",
            steps = listOf(
                "Step 1: Multiply numerator 1 by denominator 2 (a \u00D7 d).",
                "Step 2: Multiply numerator 2 by denominator 1 (b \u00D7 c).",
                "Step 3: Add or subtract those two products for the new numerator.",
                "Step 4: Multiply the two denominators together (b \u00D7 d) for the denominator."
            ),
            examples = listOf(
                TrickExample("2/3 + 3/5", "Numerator: (2\u00D75) + (3\u00D73) = 10 + 9 = 19. Denom: 3\u00D75 = 15 \u2192 19/15", "19/15"),
                TrickExample("3/4 - 1/6", "Numerator: (3\u00D76) - (1\u00D74) = 18 - 4 = 14. Denom: 4\u00D76 = 24 \u2192 14/24 = 7/12", "7/12"),
                TrickExample("5/7 + 1/2", "Numerator: (5\u00D72) + (1\u00D77) = 10 + 7 = 17. Denom: 7\u00D72 = 14 \u2192 17/14", "17/14")
            ),
            testQuestion = "What is 3/5 + 1/4?",
            testAnswer = "17/20 (Numerator: 3\u00D74 + 1\u00D75 = 17, Denominator: 5\u00D74 = 20)"
        ),
        MathTrick(
            id = "trick_all_from_9_last_from_10",
            title = "All from 9 and Last from 10",
            category = "Vedic Math",
            shortDescription = "Subtract from 1,000, 10,000, or 100,000 with zero borrowing.",
            explanation = "Ancient Vedic Sutra 'Nikhilam Navatashcaramam Dashatah'. To subtract any number from 1,000, 10,000, or 100,000, subtract every leading digit from 9, and the last non-zero digit from 10.",
            steps = listOf(
                "Step 1: Subtract every digit except the last from 9.",
                "Step 2: Subtract the final non-zero digit from 10.",
                "Step 3: Write down the digits directly from left to right."
            ),
            examples = listOf(
                TrickExample("1,000 - 357", "(9 - 3 = 6), (9 - 5 = 4), (10 - 7 = 3) \u2192 643", "643"),
                TrickExample("10,000 - 4,826", "(9 - 4 = 5), (9 - 8 = 1), (9 - 2 = 7), (10 - 6 = 4) \u2192 5,174", "5,174"),
                TrickExample("100,000 - 27,483", "(9-2=7), (9-7=2), (9-4=5), (9-8=1), (10-3=7) \u2192 72,517", "72,517")
            ),
            testQuestion = "What is 1,000 - 648?",
            testAnswer = "352 (9 - 6 = 3, 9 - 4 = 5, 10 - 8 = 2)"
        ),
        MathTrick(
            id = "trick_gauss_sum",
            title = "Gauss Consecutive Number Summation",
            category = "Arithmetic",
            shortDescription = "Sum integers from 1 to 100 or any range in 3 seconds.",
            explanation = "Young Carl Friedrich Gauss discovered that pairing numbers from both ends gives equal sums: (1 + N), (2 + N - 1), etc. The sum of integers 1 to N is simply N \u00D7 (N + 1) / 2.",
            steps = listOf(
                "Step 1: Take the last number N.",
                "Step 2: Multiply N by (N + 1).",
                "Step 3: Divide by 2 (or halve the even number first, then multiply)."
            ),
            examples = listOf(
                TrickExample("Sum 1 to 100", "100 \u00D7 101 \u00F7 2 = 50 \u00D7 101 = 5050", "5050"),
                TrickExample("Sum 1 to 50", "50 \u00D7 51 \u00F7 2 = 25 \u00D7 51 = 1275", "1275"),
                TrickExample("Sum 1 to 20", "20 \u00D7 21 \u00F7 2 = 10 \u00D7 21 = 210", "210")
            ),
            testQuestion = "What is the sum of integers from 1 to 40?",
            testAnswer = "820 (40 \u00D7 41 \u00F7 2 = 20 \u00D7 41 = 820)"
        )
    )

    val formulas: List<FormulaItem> = listOf(
        FormulaItem(
            id = "f_quadratic",
            name = "Quadratic Formula",
            category = "Algebra",
            formulaExpression = "x = (-b \u00B1 \u221A(b\u00B2 - 4ac)) / (2a)",
            variables = mapOf(
                "a" to "Coefficient of x\u00B2",
                "b" to "Coefficient of x",
                "c" to "Constant term",
                "x" to "Roots of the quadratic equation"
            ),
            explanation = "Yields exact solutions for any quadratic equation in the form ax\u00B2 + bx + c = 0.",
            solvedExample = "For 2x\u00B2 - 4x - 6 = 0: a=2, b=-4, c=-6. x = (4 \u00B1 \u221A(16 - 4(2)(-6)))/4 = (4 \u00B1 \u221A64)/4 = (4 \u00B1 8)/4 \u2192 x = 3 or x = -1.",
            relatedFormulas = listOf("f_discriminant", "f_sum_product_roots")
        ),
        FormulaItem(
            id = "f_pythagoras",
            name = "Pythagorean Theorem",
            category = "Geometry",
            formulaExpression = "a\u00B2 + b\u00B2 = c\u00B2",
            variables = mapOf(
                "a" to "Length of first leg",
                "b" to "Length of second leg",
                "c" to "Length of hypotenuse opposite 90\u00B0 angle"
            ),
            explanation = "Fundamental relation in Euclidean geometry among the three sides of a right triangle.",
            solvedExample = "If a = 5 and b = 12: c\u00B2 = 5\u00B2 + 12\u00B2 = 25 + 144 = 169 \u2192 c = 13.",
            relatedFormulas = listOf("f_heron", "f_law_of_cosines")
        ),
        FormulaItem(
            id = "f_circle_area",
            name = "Area & Circumference of Circle",
            category = "Geometry",
            formulaExpression = "A = \u03C0r\u00B2,  C = 2\u03C0r",
            variables = mapOf(
                "r" to "Radius of the circle",
                "A" to "Enclosed surface area",
                "C" to "Boundary circumference",
                "\u03C0" to "Mathematical constant (\u2248 3.14159265)"
            ),
            explanation = "Calculates exact geometric boundary length and internal surface area of a circle.",
            solvedExample = "For r = 7 cm: C \u2248 2 \u00D7 (22/7) \u00D7 7 = 44 cm. A \u2248 (22/7) \u00D7 49 = 154 cm\u00B2.",
            relatedFormulas = listOf("f_cylinder_volume", "f_sphere_volume")
        ),
        FormulaItem(
            id = "f_law_of_cosines",
            name = "Law of Cosines",
            category = "Trigonometry",
            formulaExpression = "c\u00B2 = a\u00B2 + b\u00B2 - 2ab cos(C)",
            variables = mapOf(
                "a, b, c" to "Side lengths of the triangle",
                "C" to "Angle opposite to side c"
            ),
            explanation = "Generalizes Pythagorean theorem to arbitrary triangles, solving SAS and SSS configurations.",
            solvedExample = "If a=3, b=4, C=60\u00B0: c\u00B2 = 3\u00B2 + 4\u00B2 - 2(3)(4) cos(60\u00B0) = 9 + 16 - 24(0.5) = 25 - 12 = 13 \u2192 c = \u221A13 \u2248 3.606.",
            relatedFormulas = listOf("f_pythagoras", "f_law_of_sines")
        ),
        FormulaItem(
            id = "f_power_derivative",
            name = "Calculus: Power Rule of Differentiation",
            category = "Calculus",
            formulaExpression = "d/dx [x^n] = n \u00D7 x^(n-1)",
            variables = mapOf(
                "x" to "Independent variable",
                "n" to "Constant real exponent",
                "d/dx" to "Derivative operator"
            ),
            explanation = "Differentiates monomial terms across all real power exponents.",
            solvedExample = "d/dx [5x\u00B4] = 5 \u00D7 (4x\u00B3) = 20x\u00B3.",
            relatedFormulas = listOf("f_product_rule", "f_chain_rule", "f_power_integral")
        ),
        FormulaItem(
            id = "f_cylinder_volume",
            name = "Cylinder Volume & Surface Area",
            category = "Mensuration",
            formulaExpression = "V = \u03C0r\u00B2h,  A = 2\u03C0r(r + h)",
            variables = mapOf(
                "r" to "Base circular radius",
                "h" to "Height of cylinder",
                "V" to "Volume",
                "A" to "Total surface area"
            ),
            explanation = "Computes 3D volumetric capacity and bounding area of right circular cylinders.",
            solvedExample = "For r = 3, h = 10: V = \u03C0 \u00D7 3\u00B2 \u00D7 10 = 90\u03C0 \u2248 282.74 cubic units.",
            relatedFormulas = listOf("f_circle_area", "f_sphere_volume")
        )
    )

    val quizzes: List<QuizQuestion> = listOf(
        QuizQuestion(
            id = "q1",
            topic = "Linear Equations",
            level = 2,
            difficulty = "Medium",
            question = "Solve for x: 4x - 8 = 16",
            options = listOf("x = 4", "x = 6", "x = 8", "x = 5"),
            correctIndex = 1,
            explanation = "4x = 16 + 8 = 24 \u2192 x = 24 / 4 = 6."
        ),
        QuizQuestion(
            id = "q2",
            topic = "Geometry",
            level = 2,
            difficulty = "Easy",
            question = "What is the area of a triangle with base 10 cm and height 7 cm?",
            options = listOf("70 cm\u00B2", "35 cm\u00B2", "17 cm\u00B2", "45 cm\u00B2"),
            correctIndex = 1,
            explanation = "Area = (1/2) \u00D7 base \u00D7 height = 0.5 \u00D7 10 \u00D7 7 = 35 cm\u00B2."
        ),
        QuizQuestion(
            id = "q3",
            topic = "Percentages",
            level = 1,
            difficulty = "Easy",
            question = "What is 20% of 450?",
            options = listOf("90", "80", "100", "75"),
            correctIndex = 0,
            explanation = "20% = 0.20. 0.20 \u00D7 450 = 90."
        ),
        QuizQuestion(
            id = "q4",
            topic = "Calculus",
            level = 3,
            difficulty = "Hard",
            question = "What is the derivative of f(x) = 3x\u00B2 - 5x + 8?",
            options = listOf("6x - 5", "3x - 5", "6x + 8", "x\u00B3 - 5"),
            correctIndex = 0,
            explanation = "d/dx(3x\u00B2) = 6x, d/dx(-5x) = -5, d/dx(8) = 0. f'(x) = 6x - 5."
        ),
        QuizQuestion(
            id = "q5",
            topic = "Quadratic Equations",
            level = 2,
            difficulty = "Medium",
            question = "What are the roots of x\u00B2 - 9 = 0?",
            options = listOf("x = 3 and x = -3", "x = 9 and x = -9", "x = 3 only", "x = 0 and x = 9"),
            correctIndex = 0,
            explanation = "x\u00B2 = 9 \u2192 x = \u00B1\u221A9 = \u00B13."
        ),
        QuizQuestion(
            id = "q6",
            topic = "Trigonometry",
            level = 3,
            difficulty = "Medium",
            question = "What is sin\u00B2(45\u00B0) + cos\u00B2(45\u00B0)?",
            options = listOf("1", "0.5", "2", "0"),
            correctIndex = 0,
            explanation = "Pythagorean trigonometric identity: sin\u00B2(\u03B8) + cos\u00B2(\u03B8) = 1 for any angle \u03B8."
        )
    )

    fun getMultiplicationTable(n: Int): List<Pair<String, Int>> {
        return (1..10).map { i ->
            "$n \u00D7 $i" to (n * i)
        }
    }
}
