import java.io.*;
import java.util.*;
import java.util.stream.Collectors;

class Main {
    private static final String FILE_NAME = "students.txt";
    private static final Scanner scanner = new Scanner(System.in);
    public static void main(String[] args) {
        ArrayList<Student>students = loadStudentsFromFile();
        try {
            while(true) {
                printMenu();
                int choice = readInt("Enter your choice:");
                switch(choice) {
                    case 1: addStudent(students);
                        break;
                    case 2: addMarks(students);
                        break;
                    case 3: viewReportCard(students);
                        break;
                    case 4: saveStudentsToFile(students);
                        break;
                    case 5: saveStudentsToFile(students);
                        System.out.println("Goodbye!");
                        return;
                    default: System.out.println("Invalid menu option.Please choose a number from 1 to 5.");
                }
            }
        } catch(NoSuchElementException e) {
            System.out.println("\nNo more input available.Saving and exiting.");
            saveStudentsToFile(students);
        }
    }

    private static void printMenu() {
        System.out.println("\n=====Student Report Card Management System=====");
        System.out.println("1.Add Student");
        System.out.println("2.Add Marks");
        System.out.println("3.View Report Card");
        System.out.println("4.Save Data");
        System.out.println("5.Exit");
        System.out.println("==================================================");
    }

    private static void addStudent(List<Student>students)
    {
        String id = readValidated("Enter student ID:","[A-Za-z0-9_\\-]+","ID may contain only letters,digits,'-' and '_'(no spaces).").toUpperCase();
        if(findStudent(students,id)!=null) {
            System.out.println("A student with ID"+id+"already exists.Student not added.");
            return;
        }
        String name = readValidated("Enter full name:","[A-Za-z][A-Za-z .'\\-]*","Name must start with a letter and contain only letters,spaces,'.',''' or '-'.");
        int age = readIntInRange("Enter age:",1,120);
        students.add(new Student(id,name,age));
        System.out.println("student"+id+"added successfully.");
    }

    private static void addMarks(List<Student>students) {
        if(students.isEmpty()) {
            System.out.println("No students in the system yet.Add a student first.");
            return;
        }
        String id = readNonEmpty("Enter student ID:").toUpperCase();
        Student student = findStudent(students,id);
        if(student==null) {
            System.out.println("No student found with ID"+id+".");
            return;
        }
        System.out.println("Adding marks for"+student.getName()+"("+student.getId()+")");
        boolean more = true;
        while(more) {
            String subject = readValidated("Enter subject name:","[A-Za-z0-9][A-Za-z0-9 &.\\-]*","Subjects cannot be empty and may contain letters,digits,spaces,'&','.','-'.");
            int marks = readIntInRange("Enter marks for"+subject+"(0-100):",0,100);
            student.addSubject(subject,marks);
            System.out.println("Saved"+subject+":"+marks);
            more = readYesNo("Add another subject?(y/n):");
        }
    }

    private static void viewReportCard(List<Student>students) {
        if(students.isEmpty()) {
            System.out.println("No students in the system yet.");
            return;
        }
        System.out.print("Enter student ID(or press Enter to view all):");
        String id = scanner.nextLine().trim().toUpperCase();
        if(id.isEmpty()) {
            students.forEach(s->System.out.println(s.getReportCard()));
            return;
        }
        Student student = findStudent(students,id);
        if(student==null) {
            System.out.println("No student found with ID"+id+".");
        } else {
            System.out.println(student.getReportCard());
        }
    }

    private static void saveStudentsToFile(List<Student>students) {
        try(BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_NAME))) {
            for(Student s:students) {
                writer.write(s.toFileString());
                writer.newLine();
            }
            System.out.println("Data saved to"+FILE_NAME+"("+students.size()+"student(s)).");
        } catch(IOException e) {
            System.out.println("Error:could not save data."+e.getMessage());
        }
    }

    private static ArrayList<Student>loadStudentsFromFile() {
        ArrayList<Student>students = new ArrayList<>();
        File file = new File(FILE_NAME);
        if(!file.exists()) {
            System.out.println("No saved data found.Starting fresh.");
            return students;
        }
        int lineNumber = 0;
        try(BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while((line=reader.readLine())!=null) {
                lineNumber++;
                if(line.trim().isEmpty()) continue;
                try {
                    Student s = Student.fromFileString(line);
                    if(findStudent(students,s.getId())!=null) {
                        System.out.println("Skipping line"+lineNumber+": duplicate ID"+s.getId());
                    } else {
                        students.add(s);
                    }
                } catch(IllegalArgumentException e) {
                    System.out.println("Skipping line"+lineNumber+":"+e.getMessage());
                }
            }
            System.out.println("Loaded"+students.size()+"student(s) from"+FILE_NAME+".");
        } catch(IOException e) {
        System.out.println("Error:could not read data file."+e.getMessage());
        }
        return students; 
    }

    private static Student findStudent(List<Student>students,String id) {
        for(Student s:students) {
            if(s.getId().equalsIgnoreCase(id)) return s;
        }
        return null;
    }

    private static int readInt(String prompt) {
        while(true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch(NumberFormatException e) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    private static int readIntInRange(String prompt,int min,int max) {
        while(true) {
            int value = readInt(prompt);
            if(value>=min&&value<=max) return value;
            System.out.println("Value must be between"+min+"and"+max+".");
        }
    }

    private static String readNonEmpty(String prompt) {
        while(true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            if(!line.isEmpty()) return line;
            System.out.println("This field cannot be empty.");
        }
    }

    private static String readValidated(String prompt,String regex,String errorMessage) {
        while(true) {
            String value = readNonEmpty(prompt);
            if(value.matches(regex)) return value;
            System.out.println(errorMessage);
        }
    }

    private static boolean readYesNo(String prompt) {
        while(true) {
            System.out.println(prompt);
            String line = scanner.nextLine().trim().toLowerCase();
            if(line.equals("y")||line.equals("yes")) return true;
            if(line.equals("n")||line.equals("no")) return false;
            System.out.println("Please enter y or n.");
        }
    }
}

class Student {
    private String id;
    private String name;
    private int age;
    private HashMap<String,Integer>subjects;

    public Student(String id,String name,int age) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.subjects = new HashMap<>();
    }

    public void addSubject(String subject,int marks) {
        subjects.entrySet().removeIf(e->e.getKey().equalsIgnoreCase(subject));
        subjects.put(subject,marks);
    }

    public double getAverage() {
        if(subjects.isEmpty()) {
            return 0.0;
        }
        int total = 0;
        for(int marks:subjects.values()) {
            total+=marks;
        }
        return(double) total/subjects.size();
    }

    public String getGrade() {
        if(subjects.isEmpty()) {
            return "N/A";
        }
        double avg = getAverage();
        if(avg>=90) return "A";
        if(avg>=80) return "B";
        if(avg>=70) return "C";
        if(avg>=60) return "D";
        return "F";
    }

    public String getId() {return id;}
    public String getName() {return name;}
    public int getAge() {return age;}
    public HashMap<String,Integer>getSubjects() {return subjects;}

    @Override
    public String toString() {
        return id+","+name+","+age+","+subjects.toString();
    }

    public String getReportCard() {
        StringBuilder sb = new StringBuilder();
        String line = "========================================";
        String thin = "----------------------------------------";
        sb.append("\n").append(line).append("\n");
        sb.append("      STUDENT REPORT CARD\n");
        sb.append(line).append("\n");
        sb.append(String.format("ID  :%s%n",id));
        sb.append(String.format("Name  :%s%n",name));
        sb.append(String.format("Age  :%d%n",age));
        sb.append(thin).append("\n");
        if(subjects.isEmpty()) {
            sb.append("No marks have been entered yet.\n");
        } else {
            sb.append(String.format("%-28s %s%n","Subject","Marks"));
            for(Map.Entry<String,Integer>e:new TreeMap<>(subjects).entrySet()) {
                sb.append(String.format("%-28s %d%n",e.getKey(),e.getValue()));
            }
        }
        sb.append(thin).append("\n");
        sb.append(String.format("Subjects :%d%n",subjects.size()));
        sb.append(String.format("Average :%.2f%n",getAverage()));
        sb.append(String.format("Grade :%s%n",getGrade()));
        sb.append(line);
        return sb.toString();
    }

    public String toFileString() {
        String marksText = subjects.entrySet().stream().map(e->e.getKey()+":"+e.getValue()).collect(Collectors.joining(";"));
        return id + "|" + name + "|" + age + "|" + marksText;
    }

    public static Student fromFileString(String line) {
        String[] parts = line.split("\\|",-1);
        if(parts.length!=4) {
            throw new IllegalArgumentException("Expected 4 fields but found"+parts.length);
        }
        try {
            String id = parts[0].trim();
            String name = parts[1].trim();
            int age = Integer.parseInt(parts[2].trim());
            if(id.isEmpty()||name.isEmpty()||age<=0) {
                throw new IllegalArgumentException("Missing ID/name or invalid age");
            }
            Student student = new Student(id,name,age);
            String markData = parts[3].trim();
            if(!markData.isEmpty()) {
                for(String pair:markData.split(";")) {
                    String[] sm = pair.split(":");
                    if(sm.length!=2) {
                        throw new IllegalArgumentException("Bad mark entry\""+pair+"\"");
                    }
                    int marks = Integer.parseInt(sm[1].trim());
                    if(marks<0||marks>100) {
                        throw new IllegalArgumentException("Mark out of range:"+marks);
                    }
                    student.addSubject(sm[0].trim(),marks);
                }
            }
            return student;
        } catch(NumberFormatException e) {
            throw new IllegalArgumentException("Invalid number in data:"+e.getMessage());
        }
    }
}
