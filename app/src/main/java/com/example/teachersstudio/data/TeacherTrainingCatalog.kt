package com.example.teachersstudio.data

object TeacherTrainingCatalog {
    val courses: List<TrainingCourse> = listOf(
        TrainingCourse(
            id = "modern_methodologies",
            title = "Modern Teaching Methodologies",
            category = "Pedagogy",
            durationLabel = "15 min • 3 lessons",
            description = "Shift from rote memorization to active, student-centered inquiry in Sindh classrooms.",
            lessons = listOf(
                TrainingLesson(
                    id = "mm_1",
                    title = "Active Learning vs Lecture-Only Teaching",
                    summary = "Students retain far more when they explain, draw, debate, and solve real problems during class.",
                    keyPoints = listOf(
                        "Use the 10-2 rule: speak for 10 minutes, then give 2 minutes for Think-Pair-Share.",
                        "Ask open-ended 'Why' and 'How' questions instead of only yes/no recall.",
                        "Connect abstract science and math ideas to local Sindh life (agriculture, canals, heritage)."
                    ),
                    actionChecklist = listOf(
                        "Include at least one 3-minute pair discussion in tomorrow's lesson.",
                        "End class with a 1-sentence exit ticket from every student."
                    )
                ),
                TrainingLesson(
                    id = "mm_2",
                    title = "Differentiated Instruction for Mixed-Ability Classes",
                    summary = "Support struggling learners while keeping fast finishers challenged in the same classroom.",
                    keyPoints = listOf(
                        "Tier tasks into Foundation (core concept), Practice (application), and Challenge (extension).",
                        "Use visual anchors, Sindhi/Urdu bilingual cues, and peer buddies for early readers.",
                        "Keep instructions short and numbered on the board."
                    ),
                    actionChecklist = listOf(
                        "Prepare 2 bonus challenge questions for fast finishers.",
                        "Seat peer helpers with students needing reading support."
                    )
                ),
                TrainingLesson(
                    id = "mm_3",
                    title = "Lesson Pacing & Closure",
                    summary = "A strong final 5 minutes locks learning into long-term memory.",
                    keyPoints = listOf(
                        "Write 1–2 measurable learning objectives where every student can see them.",
                        "Reserve the last 5 minutes for quick summary + 2 oral checks.",
                        "Preview tomorrow's link so students stay curious."
                    ),
                    actionChecklist = listOf(
                        "Write objectives clearly on the top-left of the board before class starts."
                    )
                )
            ),
            quiz = listOf(
                TrainingQuizQuestion(
                    question = "What is the main benefit of Think-Pair-Share?",
                    options = listOf(
                        "It keeps the room completely silent",
                        "Every student processes and articulates the idea actively",
                        "It eliminates the need for homework",
                        "It replaces the syllabus"
                    ),
                    correctIndex = 1
                ),
                TrainingQuizQuestion(
                    question = "Which closure technique best checks understanding in under 3 minutes?",
                    options = listOf(
                        "Assigning 10 pages of copying",
                        "A 1-sentence Exit Ticket on a slip of paper",
                        "Ending class 10 minutes early",
                        "Reading the chapter again silently"
                    ),
                    correctIndex = 1
                )
            )
        ),
        TrainingCourse(
            id = "classroom_management",
            title = "Positive Classroom Management",
            category = "Classroom",
            durationLabel = "12 min • 2 lessons",
            description = "Build respect, smooth routines, and calm focus in large classrooms without shouting.",
            lessons = listOf(
                TrainingLesson(
                    id = "cm_1",
                    title = "Routines That Save 10 Minutes Every Period",
                    summary = "Consistent signals for entry, transitions, and group work reduce noise automatically.",
                    keyPoints = listOf(
                        "Teach a calm attention cue (raised hand or 'Clap twice if you hear me').",
                        "Post a 3-line morning starter task so students begin working immediately.",
                        "Praise specific positive behavior ('Thank you Row 2 for opening books quietly')."
                    ),
                    actionChecklist = listOf(
                        "Practice your silent attention cue twice with each class this week."
                    )
                ),
                TrainingLesson(
                    id = "cm_2",
                    title = "De-escalating Disruptions Respectfully",
                    summary = "Correct behavior privately while protecting the student's dignity in front of peers.",
                    keyPoints = listOf(
                        "Walk closer (proximity) before interrupting your lesson.",
                        "Give a calm, brief choice: 'Work on Q2 now or sit near the front to focus.'",
                        "Never use humiliation or physical punishment; build trust and accountability."
                    ),
                    actionChecklist = listOf(
                        "Use proximity and a calm whisper before any whole-class correction."
                    )
                )
            ),
            quiz = listOf(
                TrainingQuizQuestion(
                    question = "What is the most effective first step for a mildly distracted student?",
                    options = listOf(
                        "Scold them loudly in front of the class",
                        "Move closer calmly (proximity) while continuing to teach",
                        "Send them outside immediately",
                        "Ignore the entire class"
                    ),
                    correctIndex = 1
                )
            )
        ),
        TrainingCourse(
            id = "digital_education",
            title = "Digital Education & Low-Bandwidth Tips",
            category = "Digital",
            durationLabel = "10 min • 2 lessons",
            description = "Use smartphones, PDFs, offline slides, and audio clips effectively even on slow internet.",
            lessons = listOf(
                TrainingLesson(
                    id = "de_1",
                    title = "Teaching with a Single Teacher Smartphone",
                    summary = "Turn one phone into a powerful content hub for diagrams, pronunciation, and printed handouts.",
                    keyPoints = listOf(
                        "Generate worksheets and papers in advance and cache/export them as clean PDFs.",
                        "Use Voice Teacher audio playback to model clear English/Urdu/Sindhi pronunciation.",
                        "Download key slide decks as PPTX or PDF before entering low-signal zones."
                    ),
                    actionChecklist = listOf(
                        "Export one PDF worksheet and one slide deck to test offline access."
                    )
                ),
                TrainingLesson(
                    id = "de_2",
                    title = "Digital Citizenship & Safe AI Use",
                    summary = "Model responsible, accurate, and ethical use of AI tools for students.",
                    keyPoints = listOf(
                        "Always review AI-generated papers, translations, and answer checks before finalizing.",
                        "Never upload student IDs or sensitive personal data publicly.",
                        "Teach students to verify facts using their textbook alongside digital summaries."
                    ),
                    actionChecklist = listOf(
                        "Manually verify every AI Answer Sheet evaluation before publishing marks."
                    )
                )
            ),
            quiz = listOf(
                TrainingQuizQuestion(
                    question = "Before finalizing AI-suggested marks on a handwritten answer sheet, a teacher should:",
                    options = listOf(
                        "Publish immediately without reading",
                        "Review flagged handwriting and explicitly approve final marks",
                        "Delete the rubric",
                        "Skip checking totals"
                    ),
                    correctIndex = 1
                )
            )
        ),
        TrainingCourse(
            id = "assessment_techniques",
            title = "Fair & Effective Assessment",
            category = "Assessment",
            durationLabel = "14 min • 2 lessons",
            description = "Design balanced exams, rubrics, and constructive feedback that genuinely improve scores.",
            lessons = listOf(
                TrainingLesson(
                    id = "at_1",
                    title = "Balancing Bloom's Levels in Papers",
                    summary = "A great paper tests understanding and application, not just textbook copying.",
                    keyPoints = listOf(
                        "Aim for ~40% Knowledge/Recall, ~40% Understanding/Application, ~20% Analysis.",
                        "Write unambiguous MCQ stems and avoid 'All of the above' overuse.",
                        "Always prepare a marking scheme before checking the first paper."
                    ),
                    actionChecklist = listOf(
                        "Generate your next test with a separate Marking Scheme & Answer Key."
                    )
                ),
                TrainingLesson(
                    id = "at_2",
                    title = "Formative Feedback That Motivates",
                    summary = "Actionable remarks help weak students grow instead of feeling discouraged.",
                    keyPoints = listOf(
                        "Use Two Stars & a Wish: 2 strengths + 1 concrete next step.",
                        "Track recurring class mistakes in Result Analytics to plan revision.",
                        "Celebrate improvement over previous tests, not only top rank."
                    ),
                    actionChecklist = listOf(
                        "Add a specific, encouraging remark to every student marksheet this term."
                    )
                )
            ),
            quiz = listOf(
                TrainingQuizQuestion(
                    question = "What does 'Two Stars & a Wish' feedback include?",
                    options = listOf(
                        "Only a numerical grade",
                        "Two specific strengths and one clear area to improve",
                        "A warning letter to parents",
                        "Three unrelated homework tasks"
                    ),
                    correctIndex = 1
                )
            )
        ),
        TrainingCourse(
            id = "edtech_tools",
            title = "Ed-Tech Tools for Sindh Classrooms",
            category = "Ed-Tech",
            durationLabel = "10 min • 2 lessons",
            description = "Master Smart Sindh's AI Teachers Studio workflow to save 6+ hours of prep every week.",
            lessons = listOf(
                TrainingLesson(
                    id = "et_1",
                    title = "Weekly Prep Workflow in 20 Minutes",
                    summary = "Chain lesson planner → worksheet → homework → lecture script for effortless teaching.",
                    keyPoints = listOf(
                        "Start every Monday by generating your weekly Lesson Plan in Sindhi, Urdu, or English.",
                        "Reuse the same chapter objectives to create a Worksheet and Homework Sheet.",
                        "Save strong outputs into Studio History to share or reprint next term."
                    ),
                    actionChecklist = listOf(
                        "Create and save one complete chapter bundle (Plan + Worksheet + Homework)."
                    )
                ),
                TrainingLesson(
                    id = "et_2",
                    title = "Tracking Progress with Attendance & Marksheets",
                    summary = "Connect daily attendance patterns with student exam performance.",
                    keyPoints = listOf(
                        "Take attendance in under 60 seconds inside Smart Class Management.",
                        "Review monthly attendance reports before parent-teacher meetings.",
                        "Export crisp printable marksheets with class bar-chart insights."
                    ),
                    actionChecklist = listOf(
                        "Add your first class roster and record today's attendance."
                    )
                )
            ),
            quiz = listOf(
                TrainingQuizQuestion(
                    question = "Which habit saves the most weekly teacher prep time?",
                    options = listOf(
                        "Rewriting papers manually from scratch each week",
                        "Reusing saved Studio History templates and chaining Plan → Worksheet → Homework",
                        "Avoiding written rubrics",
                        "Skipping lesson objectives"
                    ),
                    correctIndex = 1
                )
            )
        )
    )
}
