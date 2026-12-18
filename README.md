# LHM – Start Treatment Course (CP6UA19O Assignment 2)

Java 17 implementation of the **Start Treatment Course** use case designed in Assignment 1
(LH Medical case study), with OCL constraints enforced in code and JUnit 5 tests.

**Author:** Ramsia Sidhik – University of West London, Applied Software Engineering (CP6UA19O)

- 48 source files (39 application, 9 test), about 2,700 lines of code
- 59 JUnit 5 tests, all passing

## 1. Requirements
- JDK 17 or newer (`java -version`)
- Apache NetBeans (Maven built in), **or** Maven 3.8+ (`mvn -v`) from the command line

## 2. How to run

### Option A – Apache NetBeans (used for this project)
1. **File → Open Project** → select the project folder (the one containing `pom.xml`) → **Open Project**.
2. Right-click **LHM - Start Treatment Course** → **Clean and Build**. Maven downloads JUnit the first time; wait for **BUILD SUCCESS**.
3. **Run the demo:** expand **Source Packages → uk.ac.uwl.lhm.app**, right-click `Main.java` → **Run File**. The scenarios print in the Output window.
4. **Run all tests:** select the project, then **Run → Test Project**. The Output window ends with **Tests run: 59, Failures: 0, Errors: 0** and **BUILD SUCCESS**.

### Option B – command line
```bash
mvn test                                   # compile + run all 59 tests
mvn -q compile exec:java                   # run the console demo (Main)
```

## 3. Project structure (matches the A1 component model)
```
src/main/java/uk/ac/uwl/lhm/
  model/         Person, Patient, Practitioner, MedicalRecord, Allergy,
                 TreatmentCourse, Service, Operation, Consultation, Vaccination,
                 InsurancePolicy, CourseStatus, Channel
  notification/  Bridge pattern: Notification (Abstraction),
                 CourseStartedNotification, ReminderNotification (Refined Abstractions),
                 MessageSender (Implementor), EmailSender, SMSSender (Concrete Implementors)
  component/     IPatientService/PatientManager, IPractitionerService/PractitionerManager,
                 ITreatmentService/TreatmentManager, IInsuranceService/InsuranceManager,
                 INotificationService/NotificationService
  system/        ILHMSystem (provided interface), LHMSystem (system class), LHMSystemFactory (wiring)
  ocl/           Ocl (pre/post/inv checks), OclViolationException
  app/           Main (console demo), SeedData (test data)
src/test/java/uk/ac/uwl/lhm/
  model/         ServiceFeeTest, TreatmentCourseOclTest
  component/     PatientManagerTest, PractitionerManagerTest, InsuranceManagerTest
  notification/  NotificationBridgeTest, FakeMessageSender
  system/        StartTreatmentCourseIntegrationTest
```

## 4. Use case flow → code
| A1 step | ILHMSystem call |
|---|---|
| 2 Register / Find Patient | `registerPatient(details)` / `findPatient(id)` |
| A1 Check Allergies & History | `checkAllergies(patientId)` |
| 3 Allocate Practitioner (+A2) | `allocatePractitioner(patientId)` |
| 6 create course (PENDING) | `startTreatment(patientId, practitionerId)` |
| 4 Estimate Treatment Cost (+A3) | `estimateCost(courseId, services, weeks)` |
| 5–7 agree, insurance (A4/A5), start, notify | `agreeEstimate(courseId)` |
| A3 patient still declines | `cancelCourse(courseId)` |

## 5. Business rules and OCL
| ID | Business rule | OCL |
|---|---|---|
| BR01 | A patient is registered only once; ids are unique | `context PatientManager::registerPatient(d) pre: not self.patients->exists(p \| p.name = d.name and p.dateOfBirth = d.dateOfBirth)` / `post: self.patients->size() = self.patients@pre->size() + 1` / `inv: self.patients->isUnique(personId)` |
| BR02 | A person has a name and a date of birth not in the future | `context Person inv: self.name.size() > 0 and self.dateOfBirth <= today` |
| BR03 | Every patient has exactly one medical record | `context Patient inv: self.medicalRecord->size() = 1` |
| BR04 | Every course has exactly one contact practitioner | `context TreatmentCourse inv: self.contactPractitioner->size() = 1` |
| BR05 | Only an available practitioner can be allocated | `context PractitionerManager::allocatePractitioner() pre: self.practitioners->exists(p \| p.isAvailable())` / `post: self.practitioners->includes(result)` |
| BR06 | A practitioner's open courses never exceed their caseload | `context Practitioner inv: self.courses->select(c \| c.status <> CourseStatus::CANCELLED)->size() <= self.maxCaseload` |
| BR07 | Fees and estimates are never negative | `context Service inv: self.baseFee >= 0`; `context TreatmentCourse inv: self.estimatedCost >= 0` |
| BR08 | A vaccine the patient is allergic to cannot be added | `context TreatmentCourse::addService(s : Service) pre: s.oclIsTypeOf(Vaccination) implies not self.patient.medicalRecord.allergies->exists(a \| a.substance = s.oclAsType(Vaccination).vaccineType)` / `post: self.services->includes(s) and self.services->size() = self.services@pre->size() + 1` |
| BR09 | The total is the sum of all service fees | `context TreatmentCourse::calculateTotal() : Real post: result = self.services->collect(s \| s.calculateFee())->sum()` |
| BR10 | Services are added and estimates agreed only while PENDING, and a course needs at least one service | `context TreatmentCourse::agreeCost() pre: self.status = CourseStatus::PENDING and self.services->notEmpty()` |
| BR11 | A course starts only after the client agrees the cost | `context TreatmentCourse::start(today : Date) pre: self.costAgreed = true` / `post: self.status = CourseStatus::ACTIVE and self.startDate = today`; `inv: self.status = CourseStatus::ACTIVE implies self.costAgreed` |
| BR12 | Insurer surcharge is between 0% and 50% | `context InsurancePolicy inv: self.surchargeRate >= 0 and self.surchargeRate <= 0.5` |
| BR13 | Only the patient's own, valid policy can cover a course | `context TreatmentCourse::applyInsurance(p, today) pre: self.patient.policies->includes(p) and p.isValid(today)` / `post: self.surcharge = p.calculateSurcharge(self.estimatedCost)` |
| BR14 | Patient and practitioner are both notified when a course starts | `context LHMSystem::agreeEstimate(id) post: result.notifications->size() = result.notifications@pre->size() + 2` |
| BR15 | The estimated duration is greater than zero | `context TreatmentCourse inv: self.estimatedDurationWeeks > 0` |

A broken constraint throws `OclViolationException`; its message gives the rule id and the OCL text.

## 6. Seed data (`app/SeedData.java`)
All names, insurers and policy numbers are invented for testing.
| Id | Who | Purpose |
|---|---|---|
| S001 | Dr Amira Khan – off duty | forces the allocation loop to move on |
| S002 | Dr James Okafor – caseload 3, email | default contact practitioner |
| S003 | Dr Lena Novak – caseload 2, SMS | second practitioner |
| P001 | Sara Ahmed – history, Penicillin + Influenza allergies, valid policy (10%) | main scenario, A1, A4, BR08 |
| P002 | Omar Haddad – history, expired policy, SMS | A5 |
| P003 | Lucy Brennan – new walk-in, no history, self-pay | new patient path |

Email and SMS delivery is simulated: messages are printed to the console and kept in an outbox, not actually sent.
