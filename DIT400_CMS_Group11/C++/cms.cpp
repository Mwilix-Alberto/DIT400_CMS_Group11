#include <iostream>
#include <fstream>
#include <sstream>
#include <string>
using namespace std;

// === Member B Section: Course Data & CRUD Operations ===
const int MAX = 1000;
string courseIds[MAX];
string titles[MAX];
int    creditHours[MAX];
int    courseCount = 0;

int strToInt(const string &s) {
    stringstream ss(s);
    int x = 0; ss >> x;
    return x;
}
void loadCourses() {
    ifstream fin("courses.txt");
    string line;
    while (getline(fin, line)) {
        string id, title, hrs;
        stringstream ss(line);
        if (getline(ss, id, ',') && getline(ss, title, ',') && getline(ss, hrs)) {
            int h; stringstream hh(hrs); hh >> h;
            courseIds[courseCount] = id;
            titles[courseCount]    = title;
            creditHours[courseCount] = h;
            courseCount++;
        }
    }
    fin.close();
}
void saveCourses() {
    ofstream fout("courses.txt");
    for (int i = 0; i < courseCount; i++)
        fout << courseIds[i] << "," << titles[i] << "," << creditHours[i] << "\n";
    fout.close();
}
void addCourse() {
    if (courseCount >= MAX) { cout<<"Limit reached\n"; return; }
    string id, title; int hrs;
    cout << "Course ID: ";   cin >> id;
    for (int i=0;i<courseCount;i++)
        if (courseIds[i]==id) { cout<<"Duplicate ID!\n"; return; }
    cin.ignore();
    cout << "Title: ";       getline(cin, title);
    cout << "Credit Hours (1-6): "; cin >> hrs;
    if (hrs<1||hrs>6) { cout<<"Invalid hours\n"; return; }
    courseIds[courseCount]=id; titles[courseCount]=title; creditHours[courseCount]=hrs;
    courseCount++; saveCourses();
    cout<<"Course added.\n";
}
void deleteCourse() {
    string id; cout<<"Course ID to delete: "; cin>>id;
    for (int i=0;i<courseCount;i++){
        if (courseIds[i]==id){
            for (int j=i;j<courseCount-1;j++){
                courseIds[j]=courseIds[j+1];
                titles[j]=titles[j+1];
                creditHours[j]=creditHours[j+1];
            }
            courseCount--; saveCourses(); cout<<"Deleted.\n"; return;
        }
    }
    cout<<"Not found.\n";
}
void listCourses() {
    cout<<"\n--- All Courses ---\n";
    for(int i=0;i<courseCount;i++)
        cout<<courseIds[i]<<" | "<<titles[i]<<" | "<<creditHours[i]<<"\n";
}

// === Member C Section: Course Search & Update ===
void searchCourse() {
    cin.ignore();
    string key; cout<<"Search by ID or title substring: "; getline(cin,key);
    bool found=false;
    for(int i=0;i<courseCount;i++){
        if(courseIds[i]==key || titles[i].find(key)!=string::npos){
            cout<<courseIds[i]<<" | "<<titles[i]<<" | "<<creditHours[i]<<"\n";
            found=true;
        }
    }
    if(!found) cout<<"No match.\n";
}
void updateCourse() {
    string id; cout<<"Course ID to update: "; cin>>id;
    for(int i=0;i<courseCount;i++){
        if(courseIds[i]==id){
            cin.ignore();
            cout<<"New Title: "; getline(cin,titles[i]);
            cout<<"New Credit Hours: "; int h; cin>>h;
            if(h>=1 && h<=6){ creditHours[i]=h; saveCourses(); cout<<"Updated.\n";}
            else cout<<"Invalid hours.\n";
            return;
        }
    }
    cout<<"Course not found.\n";
}

// === Member A Section: Authentication & File I/O ===
bool login() {
    string id, pin;
    cout<<"Enter Your Student ID Number: "; cin>>id;
    cout<<"Enter Your PIN: "; cin>>pin;
    ifstream fin("users.txt");
    string line;
    while(getline(fin,line)){
        size_t c=line.find(',');
        if(c!=string::npos){
            string uid=line.substr(0,c);
            string upin=line.substr(c+1);
            if(uid==id && upin==pin) return true;
        }
    }
    return false;
}
void registerUser() {
    string fullName, dob, id, pin;
    cin.ignore();
    cout<<"Enter Your Full Name: "; getline(cin,fullName);
    cout<<"Enter your Date of Birth (YYYYMMDD): "; cin>>dob;
    cout<<"Create Student ID: "; cin>>id;
    cout<<"Create PIN: "; cin>>pin;
    ofstream fout("users.txt", ios::app);
    fout<<id<<","<<pin<<"\n";
    fout.close();
    cout<<"Registered. Use your ID/PIN to log in.\n";
}

int main(){
    loadCourses();
    cout<<"Choose an option:\n1.Log in\n2.Register\n";
    int option; cin>>option;
    bool ok=false;
    if(option==1){
        ok=login();
        if(!ok){ cout<<"Login failed.\n"; return 0; }
    }else if(option==2){
        registerUser();
        return 0; // end after registration
    }else{
        cout<<"Enter a valid option\n"; return 0;
    }

    // Logged in: show menu
    int ch;
    do{
        cout<<"\n1.Add 2.Delete 3.Search 4.Update 5.List 6.Exit\nChoice: ";
        cin>>ch;
        switch(ch){
            case 1: addCourse(); break;
            case 2: deleteCourse(); break;
            case 3: searchCourse(); break;
            case 4: updateCourse(); break;
            case 5: listCourses(); break;
            case 6: cout<<"Goodbye!\n"; break;
            default: cout<<"Invalid.\n";
        }
    }while(ch!=6);
    return 0;
}
