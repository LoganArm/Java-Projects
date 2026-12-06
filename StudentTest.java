class DateOfBirth {
    int month;
    int day;
    int year;

    DateOfBirth(int month, int day, int year) {
        this.month = month;
        this.day = day;
        this.year = year;
    }

    String getDate() {
        return month + "/" + day + "/" + year;
    }
}

class Student {

    
    static int studentCount = 0;
    static final int MAX_COURSES = 6;     

    
    String name;
    DateOfBirth dob;
    String email;
    String phone;
    String stage;
    String[] courses = new String[MAX_COURSES];

    
    Student(String name, DateOfBirth dob, String email, String phone, String stage, String[] courses) {
        this.name = name;
        this.dob = dob;
        this.email = email;
        this.phone = phone;
        this.stage = stage;
        this.courses = courses;
        studentCount++;                   
    }

    
    static int getStudentCount() {
        return studentCount;
    }

    static void displayStudentCount() {
        System.out.println("Total students created: " + studentCount);
    }

    
    void printMe() {
        System.out.println("Name:    " + name);
        System.out.println("Born:    " + dob.getDate());
        System.out.println("Email:   " + email);
        System.out.println("Phone:   " + phone);
        System.out.println("Stage:   " + stage);
        System.out.println("Courses:");
        for (String course : courses) {
            System.out.println("  - " + course);
        }
        System.out.println();
    }
}

public class StudentTest {
    public static void main(String[] args) {

        Student s1 = new Student("Ava Smith", new DateOfBirth(3, 14, 2007), "ava@email.com",
                "555-0101", "Freshman", new String[] {"Java", "Math"});

        Student s2 = new Student("Ben Jones", new DateOfBirth(8, 2, 2005), "ben@email.com",
                "555-0102", "Junior", new String[] {"Java", "Databases", "Networking", "English"});

        Student s3 = new Student("Cara Lee", new DateOfBirth(11, 21, 2006), "cara@email.com",
                "555-0103", "Sophomore", new String[] {"Java", "Math", "Physics", "History", "Art", "Biology"});

        s1.printMe();
        s2.printMe();
        s3.printMe();

        Student.displayStudentCount();
    }
}