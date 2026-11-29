class Student {

    // Properties
    String name;
    int age;
    String email;
    String phone;
    String stage;
    String[] courses = new String[6];   // room for up to 6 courses

    // Constructor: sets all the properties
    Student(String name, int age, String email, String phone, String stage, String[] courses) {
        this.name = name;
        this.age = age;
        this.email = email;
        this.phone = phone;
        this.stage = stage;
        this.courses = courses;
    }

    // Prints all of the student's information
    void printMe() {
        System.out.println("Name:    " + name);
        System.out.println("Age:     " + age);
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

        // Three students, each with a different number of courses
        Student s1 = new Student("Ava Smith", 19, "ava@email.com", "555-0101", "Freshman",
                new String[] {"Java", "Math"});

        Student s2 = new Student("Ben Jones", 21, "ben@email.com", "555-0102", "Junior",
                new String[] {"Java", "Databases", "Networking", "English"});

        Student s3 = new Student("Cara Lee", 20, "cara@email.com", "555-0103", "Sophomore",
                new String[] {"Java", "Math", "Physics", "History", "Art", "Biology"});

        s1.printMe();
        s2.printMe();
        s3.printMe();
    }
}