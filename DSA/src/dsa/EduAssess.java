package dsa;

import java.util.Scanner;

/* ================= STUDENT ================= */

class Student {

    int hallTicket;
    String name;

    int marks[] = new int[5];
    int total;

    Student(int ht,String n){
        hallTicket=ht;
        name=n;
    }

    void setMarks(int m[]){

        total=0;

        for(int i=0;i<5;i++){
            marks[i]=m[i];
            total+=m[i];
        }
    }

    void recalculateTotal(){

        total=0;

        for(int i=0;i<5;i++)
            total+=marks[i];
    }

    void display(){

        System.out.println("\nHallTicket: "+hallTicket);
        System.out.println("Name: "+name);

        for(int i=0;i<5;i++)
            System.out.println("Subject "+(i+1)+" : "+marks[i]);

        System.out.println("Total: "+total);
    }
}

/* ================= HASH TABLE ================= */

class HashTable {

    Student table[] = new Student[200];

    int hash(int ht){
        return ht % 200;
    }

    void insert(Student s){
        table[hash(s.hallTicket)] = s;
    }

    Student search(int ht){
        return table[hash(ht)];
    }
}

/* ================= STACK (UNDO MARKS) ================= */

class MarksStack {

    int marksStack[][] = new int[100][5];
    int hallTicket[] = new int[100];

    int top=-1;

    void push(int ht,int marks[]){

        top++;

        hallTicket[top]=ht;

        for(int i=0;i<5;i++)
            marksStack[top][i]=marks[i];
    }

    int[] pop(){

        int temp[] = new int[5];

        for(int i=0;i<5;i++)
            temp[i]=marksStack[top][i];

        top--;

        return temp;
    }

    int getHallTicket(){
        return hallTicket[top];
    }

    boolean isEmpty(){
        return top==-1;
    }
}

/* ================= QUEUE (REVALUATION) ================= */

class RevaluationQueue {

    int hallTicket[] = new int[100];
    int subjectIndex[] = new int[100];

    int front=-1;
    int rear=-1;

    void enqueue(int ht,int sub){

        if(front==-1)
            front=0;

        rear++;

        hallTicket[rear]=ht;
        subjectIndex[rear]=sub;
    }

    void dequeue(){
        front++;
    }

    boolean isEmpty(){
        return front==-1 || front>rear;
    }
}

/* ================= CIRCULAR QUEUE (EXAMINERS) ================= */

class ExaminerCircularQueue {

    String examiners[]={"ProfA","ProfB","ProfC"};

    int size=examiners.length;

    int index=0;

    String getExaminer(){

        String e=examiners[index];

        index=(index+1)%size;

        return e;
    }
}

/* ================= MAX HEAP ================= */

class MaxHeap {

    Student heap[]=new Student[100];

    int size=0;

    void insert(Student s){

        heap[size]=s;

        int i=size;

        while(i>0 && heap[(i-1)/2].total < heap[i].total){

            Student temp=heap[i];
            heap[i]=heap[(i-1)/2];
            heap[(i-1)/2]=temp;

            i=(i-1)/2;
        }

        size++;
    }

    void showTop(){

        if(size==0){
            System.out.println("No Students");
            return;
        }

        System.out.println("\nTop Ranked Student");
        heap[0].display();
    }
}

/* ================= MAIN SYSTEM ================= */

public class EduAssess {

    static Scanner sc=new Scanner(System.in);

    static HashTable students=new HashTable();
    static MarksStack undoStack=new MarksStack();
    static RevaluationQueue revalQueue=new RevaluationQueue();
    static ExaminerCircularQueue examinerQueue=new ExaminerCircularQueue();
    static MaxHeap heap=new MaxHeap();

    /* ---------- ADD STUDENT ---------- */

    static void addStudent(){

        System.out.print("HallTicket: ");
        int ht=sc.nextInt();

        System.out.print("Name: ");
        String name=sc.next();

        Student s=new Student(ht,name);

        students.insert(s);

        System.out.println("Student Added");
    }

    /* ---------- ENTER MARKS ---------- */

    static void enterMarks(){

        System.out.print("HallTicket: ");
        int ht=sc.nextInt();

        Student s=students.search(ht);

        if(s==null){
            System.out.println("Student Not Found");
            return;
        }

        undoStack.push(ht,s.marks);

        int m[]=new int[5];

        System.out.println("Enter 5 Subject Marks");

        for(int i=0;i<5;i++)
            m[i]=sc.nextInt();

        s.setMarks(m);

        heap.insert(s);

        System.out.println("Marks Updated");
    }

    /* ---------- UNDO MARKS ---------- */

    static void undoMarks(){

        if(undoStack.isEmpty()){
            System.out.println("Nothing to Undo");
            return;
        }

        int ht=undoStack.getHallTicket();

        Student s=students.search(ht);

        int old[]=undoStack.pop();

        s.setMarks(old);

        System.out.println("Marks Restored");
    }

    /* ---------- REQUEST REVALUATION ---------- */

    static void requestRevaluation(){

        System.out.print("HallTicket: ");
        int ht=sc.nextInt();

        Student s=students.search(ht);

        if(s==null){
            System.out.println("Student Not Found");
            return;
        }

        System.out.println("Select Subject (1-5)");

        int sub=sc.nextInt();

        revalQueue.enqueue(ht,sub);

        System.out.println("Revaluation Request Added To Queue");
    }

    /* ---------- PROCESS REVALUATION ---------- */

    static void processRevaluation(){

        if(revalQueue.isEmpty()){
            System.out.println("No Revaluation Requests");
            return;
        }

        int ht=revalQueue.hallTicket[revalQueue.front];
        int sub=revalQueue.subjectIndex[revalQueue.front];

        Student s=students.search(ht);

        System.out.println("\nProcessing Request");

        /* Examiner Assigned */

        String examiner=examinerQueue.getExaminer();

        System.out.println("Examiner Assigned: "+examiner);

        /* Examiner Checks Answer Sheet */

        System.out.println("Examiner Checking Answer Sheet...");

        /* Admin enters updated marks */

        System.out.print("Enter Updated Marks: ");
        int newMarks=sc.nextInt();

        /* Subject Marks Updated */

        s.marks[sub-1]=newMarks;

        /* Total Recalculated */

        s.recalculateTotal();

        System.out.println("Marks Updated Successfully");

        revalQueue.dequeue();
    }

    /* ---------- SHOW STUDENT ---------- */

    static void showStudent(){

        System.out.print("HallTicket: ");
        int ht=sc.nextInt();

        Student s=students.search(ht);

        if(s!=null)
            s.display();
        else
            System.out.println("Student Not Found");
    }

    /* ---------- MENU ---------- */

    public static void main(String args[]){

        int choice;

        do{

            System.out.println("\n===== EduAssess System =====");

            System.out.println("1 Add Student");
            System.out.println("2 Enter Marks");
            System.out.println("3 Undo Marks");
            System.out.println("4 Request Revaluation");
            System.out.println("5 Process Revaluation");
            System.out.println("6 Show Student");
            System.out.println("7 Show Top Student");
            System.out.println("8 Exit");

            System.out.print("Choice: ");
            choice=sc.nextInt();

            switch(choice){

                case 1: addStudent(); break;
                case 2: enterMarks(); break;
                case 3: undoMarks(); break;
                case 4: requestRevaluation(); break;
                case 5: processRevaluation(); break;
                case 6: showStudent(); break;
                case 7: heap.showTop(); break;
                case 8: System.out.println("System Closed"); break;
                default: System.out.println("Invalid Choice");
            }

        }while(choice!=8);
    }
}