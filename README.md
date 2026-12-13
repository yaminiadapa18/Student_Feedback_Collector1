# Student_Feedback_Collector1
A Core Java console application for collecting feedback on one classroom course. The teacher registers students. Each student submits three ratings and a comment, and can replace their own response later. The teacher views the responses and the average ratings.

Features
Two roles: Teacher (built-in, ID 0) and Student (generated IDs)
Register students with unique roll numbers
Submit or replace feedback: Clarity, Examples and Pace rated from 1 to 5, plus a comment
View feedback (students see their own, the teacher sees all submitted responses)
Course summary with averages per criterion, submitted and pending counts
Records saved in text files and loaded again on restart
Input validation on every menu and field
Core Java skills demonstrated
Skill	Use in this project
OOP	User, Teacher and Student: inheritance, private fields, method overriding
Arrays	int[3] stores the Clarity, Examples and Pace ratings
Collections	ArrayList stores students, HashSet prevents duplicate roll numbers
File handling	Records saved in students.txt, averages written to report.txt
Modules
Student records: name and roll number are required. The roll number is trimmed and uppercased with Locale.ROOT, and duplicates are rejected. New students start with ratings [0,0,0] and an empty comment, which means no response yet.
Feedback entry: all three ratings (1 to 5) and a comment are required. The whole response is validated before the saved one is replaced. A student can replace only their own response.
Feedback view: students see their own ratings with criterion names and comment. The teacher sees submitted responses with student IDs. [0,0,0] shows "Feedback not submitted" and is never counted as a rating.
Course summary: counts students with all three ratings from 1 to 5 as submitted, totals each criterion, and divides by the submitted count using double, shown with two decimals. If nobody has submitted, it shows "No feedback yet". It then offers to save the report.
Console menus
MAIN MENU
1. Teacher menu
2. Student menu
0. Exit

TEACHER MENU
1. Register student
2. View students
3. View submitted feedback
4. View and save course summary
0. Back

STUDENT MENU
Enter student ID: 1
1. View my profile
2. Submit or replace my feedback
3. View my feedback
0. Back
Class design
Class	Responsibility
User (abstract)	id, name, abstract showProfile()
Teacher extends User	Built-in teacher, overrides showProfile()
Student extends User	rollNumber, comment, int[] ratings, submitFeedback(), getRatings()
FeedbackService	Student list and roll-number set; registerStudent(), submitFeedback(), viewFeedback(), showReport()
FileManager	Loads and saves records, saveReport()
Main	One Scanner, console menus, main()
OOP concepts
Encapsulation: private fields, a complete change is validated before saving, arrays copied with clone()
Inheritance: Teacher and Student extend User
Abstraction: User is abstract and declares showProfile()
Polymorphism: a User reference calls the Student version of showProfile() for a Student object
Composition: Student contains its ratings, FeedbackService contains the student list and roll-number set
Data files

Files are stored in the data folder, one record per line.

data/students.txt (format: id|name|rollNumber|ratings|comment):

1|Anu Shah|CSE001|4,5,3|More practice would help
2|Ravi Das|CSE002|5,3,4|Examples were useful
3|Meena Roy|CSE003|0,0,0|

data/report.txt holds the readable course totals. It is only written, never loaded.

How saving and loading work:

UTF-8 BufferedReader and BufferedWriter, closed with try-with-resources
At startup every record is validated, and the data is accepted only if all records are valid
Each save writes a temporary file first, then replaces the original with Files.move and REPLACE_EXISTING
If saving fails, the error is shown and the change is cancelled in memory
Sample run
Teacher registers Anu with roll CSE001
Student 1 saved. Feedback not submitted.
Student 1 submits feedback
Clarity: 4 | Examples: 5 | Pace: 3
Comment: More practice would help
Feedback saved.
Teacher views summary
Submitted: 1 | Pending: 0
Clarity: 4.00 | Examples: 5.00 | Pace: 3.00
How to run

Requirements: JDK 21 and any Java IDE (Eclipse or IntelliJ IDEA), or the command line.

bash
javac *.java
java Main

If your classes are inside a package or a src folder, compile and run them from there instead.

Tests performed
Test	Expected result
Wrong menu choice or non-numeric input	Error shown, asks again
Register cse001 after CSE001	Duplicate roll number refused
Rating 0 or 6	Response rejected
Blank comment	Response rejected
Summary with no submissions	"No feedback yet", no division by zero
Replace a student's response	Still counted once
Load [4,0,3], or [0,0,0] with a comment	Inconsistent record rejected
Save records and restart	Same records load, IDs continue
