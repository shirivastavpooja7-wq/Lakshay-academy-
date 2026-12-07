const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_UID = "admin_pooja";
const TEACHER_UID = "teacher_rahul";
const STUDENT_UID = "student_aarav";
const OTHER_STUDENT_UID = "student_neha";
const PARENT_UID = "parent_vikram";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

const pastDate = (msAgo = 2000) => new Date(Date.now() - msAgo);

async function seedUsers() {
  const now = pastDate(5000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(ADMIN_UID).set({
      uid: ADMIN_UID,
      name: "Pooja Admin",
      email: "shirivastavpooja7@gmail.com",
      role: "ADMIN",
      requestedRole: "ADMIN",
      approved: true,
      preferredLanguage: "en",
      createdAt: now,
      updatedAt: now,
    });
    await db.collection("users").doc(TEACHER_UID).set({
      uid: TEACHER_UID,
      name: "Rahul Sir",
      email: "rahul@lakshya.edu",
      role: "TEACHER",
      requestedRole: "TEACHER",
      classId: "class_10",
      approved: true,
      preferredLanguage: "en",
      createdAt: now,
      updatedAt: now,
    });
    await db.collection("users").doc(STUDENT_UID).set({
      uid: STUDENT_UID,
      name: "Aarav Sharma",
      email: "aarav@lakshya.edu",
      role: "STUDENT",
      requestedRole: "STUDENT",
      classId: "class_10",
      rollNumber: "LA-101",
      approved: true,
      preferredLanguage: "en",
      createdAt: now,
      updatedAt: now,
    });
    await db.collection("users").doc(OTHER_STUDENT_UID).set({
      uid: OTHER_STUDENT_UID,
      name: "Neha Verma",
      email: "neha@lakshya.edu",
      role: "STUDENT",
      requestedRole: "STUDENT",
      classId: "class_10",
      rollNumber: "LA-102",
      approved: true,
      preferredLanguage: "hi",
      createdAt: now,
      updatedAt: now,
    });
    await db.collection("users").doc(PARENT_UID).set({
      uid: PARENT_UID,
      name: "Vikram Sharma",
      email: "vikram@lakshya.edu",
      role: "PARENT",
      requestedRole: "PARENT",
      linkedStudentId: STUDENT_UID,
      approved: true,
      preferredLanguage: "hi",
      createdAt: now,
      updatedAt: now,
    });
  });
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users are denied across collections", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("users").doc(STUDENT_UID).get());
  await assertFails(unauth.collection("notices").get());
  await assertFails(unauth.collection("notifications").get());
  await assertFails(unauth.collection("fees").get());
});

test("Bootstrap admin requires verified email (blocks email spoofing)", async () => {
  const spoofed = testEnv
    .authenticatedContext("spoof_uid", {
      email: "shirivastavpooja7@gmail.com",
      email_verified: false,
    })
    .firestore();
  await assertFails(
    spoofed.collection("users").doc("spoof_uid").set({
      uid: "spoof_uid",
      name: "Spoofer",
      email: "shirivastavpooja7@gmail.com",
      role: "ADMIN",
      requestedRole: "ADMIN",
      approved: true,
      preferredLanguage: "en",
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );

  const realBootstrap = testEnv
    .authenticatedContext(ADMIN_UID, {
      email: "shirivastavpooja7@gmail.com",
      email_verified: true,
    })
    .firestore();
  await assertSucceeds(
    realBootstrap.collection("users").doc(ADMIN_UID).set({
      uid: ADMIN_UID,
      name: "Pooja Admin",
      email: "shirivastavpooja7@gmail.com",
      role: "ADMIN",
      requestedRole: "ADMIN",
      approved: true,
      preferredLanguage: "en",
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );
});

test("User self-signup allows STUDENT/PARENT/TEACHER but blocks ADMIN escalation and shadow fields", async () => {
  const newUser = testEnv.authenticatedContext("new_user_1").firestore();
  await assertSucceeds(
    newUser.collection("users").doc("new_user_1").set({
      uid: "new_user_1",
      name: "Riya Gupta",
      email: "riya@example.com",
      role: "STUDENT",
      requestedRole: "STUDENT",
      approved: true,
      preferredLanguage: "en",
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );

  // Cannot self-escalate role on update
  await assertFails(
    newUser.collection("users").doc("new_user_1").update({
      role: "ADMIN",
      updatedAt: pastDate(500),
    })
  );

  // Can update non-RBAC fields (phone, preferredLanguage, fcmToken)
  await assertSucceeds(
    newUser.collection("users").doc("new_user_1").update({
      phone: "9876543210",
      preferredLanguage: "hi",
      fcmToken: "sample_fcm_token_xyz",
      updatedAt: pastDate(500),
    })
  );

  // Cannot inject shadow field or @DocumentId 'id'
  const newUser2 = testEnv.authenticatedContext("new_user_2").firestore();
  await assertFails(
    newUser2.collection("users").doc("new_user_2").set({
      id: "new_user_2",
      uid: "new_user_2",
      name: "Bad Payload",
      email: "bad@example.com",
      role: "STUDENT",
      requestedRole: "STUDENT",
      approved: true,
      preferredLanguage: "en",
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );
});

test("PII Isolation: student cannot read another student's profile or fees", async () => {
  await seedUsers();
  const studentDb = testEnv.authenticatedContext(STUDENT_UID).firestore();
  await assertSucceeds(studentDb.collection("users").doc(STUDENT_UID).get());
  await assertFails(studentDb.collection("users").doc(OTHER_STUDENT_UID).get());
  await assertFails(studentDb.collection("users").get());
  await assertSucceeds(
    studentDb.collection("users").where("uid", "==", STUDENT_UID).get()
  );
});

test("Attendance, Results & Fees: staff writes; student & linked parent read scoped; other student denied", async () => {
  await seedUsers();
  const teacherDb = testEnv.authenticatedContext(TEACHER_UID).firestore();
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, {
      email: "shirivastavpooja7@gmail.com",
      email_verified: true,
    })
    .firestore();
  const studentDb = testEnv.authenticatedContext(STUDENT_UID).firestore();
  const otherStudentDb = testEnv.authenticatedContext(OTHER_STUDENT_UID).firestore();
  const parentDb = testEnv.authenticatedContext(PARENT_UID).firestore();

  await assertSucceeds(
    teacherDb.collection("attendance").doc("att_1").set({
      studentId: STUDENT_UID,
      studentName: "Aarav Sharma",
      classId: "class_10",
      date: "2026-12-07",
      status: "PRESENT",
      markedByUid: TEACHER_UID,
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );

  await assertSucceeds(
    adminDb.collection("fees").doc("fee_1").set({
      studentId: STUDENT_UID,
      studentName: "Aarav Sharma",
      classId: "class_10",
      monthLabel: "December 2026",
      amountInr: 2500,
      dueDate: "2026-12-10",
      status: "PENDING",
      updatedByUid: ADMIN_UID,
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );

  // Scoped reads succeed for student & linked parent
  await assertSucceeds(
    studentDb.collection("attendance").where("studentId", "==", STUDENT_UID).get()
  );
  await assertSucceeds(
    parentDb.collection("attendance").where("studentId", "==", STUDENT_UID).get()
  );
  await assertSucceeds(
    parentDb.collection("fees").where("studentId", "==", STUDENT_UID).get()
  );

  // Unfiltered reads or other student's records fail
  await assertFails(studentDb.collection("attendance").get());
  await assertFails(otherStudentDb.collection("attendance").doc("att_1").get());
  await assertFails(otherStudentDb.collection("fees").doc("fee_1").get());
  // Teacher cannot create fees (Admin only)
  await assertFails(
    teacherDb.collection("fees").doc("fee_2").set({
      studentId: STUDENT_UID,
      studentName: "Aarav Sharma",
      classId: "class_10",
      monthLabel: "January 2027",
      amountInr: 2500,
      dueDate: "2027-01-10",
      status: "PENDING",
      updatedByUid: TEACHER_UID,
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );
});

test("Push Notifications: staff broadcasts, targeted users query & mark read only", async () => {
  await seedUsers();
  const teacherDb = testEnv.authenticatedContext(TEACHER_UID).firestore();
  const studentDb = testEnv.authenticatedContext(STUDENT_UID).firestore();

  await assertSucceeds(
    teacherDb.collection("notifications").doc("notif_1").set({
      title: "Science Test Tomorrow",
      body: "Revise chapters 4 and 5.",
      category: "EXAM",
      priority: "URGENT",
      targetRole: "STUDENT",
      targetClassId: "class_10",
      senderUid: TEACHER_UID,
      senderName: "Rahul Sir",
      senderRole: "TEACHER",
      readByUids: [],
      createdAt: pastDate(),
    })
  );

  // Student filtered query matching rule succeeds; unfiltered fails
  await assertSucceeds(
    studentDb
      .collection("notifications")
      .where("targetRole", "in", ["ALL", "STUDENT"])
      .get()
  );
  await assertFails(studentDb.collection("notifications").get());

  // Student can mark readByUids, but cannot edit title
  await assertSucceeds(
    studentDb.collection("notifications").doc("notif_1").update({
      readByUids: [STUDENT_UID],
    })
  );
  await assertFails(
    studentDb.collection("notifications").doc("notif_1").update({
      title: "Hacked Notice",
    })
  );
});

test("Forms & Homework Submissions: student submits; admin reviews", async () => {
  await seedUsers();
  const studentDb = testEnv.authenticatedContext(STUDENT_UID).firestore();
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, {
      email: "shirivastavpooja7@gmail.com",
      email_verified: true,
    })
    .firestore();

  await assertSucceeds(
    studentDb.collection("formSubmissions").doc("form_1").set({
      formType: "ADMISSION",
      submittedByUid: STUDENT_UID,
      submittedByName: "Aarav Sharma",
      applicantName: "Kabir Sharma",
      phone: "9811001122",
      className: "Class 9",
      details: "Seeking admission for Science & Maths batch.",
      status: "PENDING",
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );

  await assertSucceeds(
    studentDb
      .collection("formSubmissions")
      .where("submittedByUid", "==", STUDENT_UID)
      .get()
  );
  await assertFails(studentDb.collection("formSubmissions").get());

  await assertSucceeds(
    adminDb.collection("formSubmissions").doc("form_1").update({
      status: "APPROVED",
      updatedAt: pastDate(500),
    })
  );
});

test("Schedules (classes & exams): Admin and Teacher can upload; mixed-case bootstrap email works", async () => {
  await seedUsers();
  const mixedAdminDb = testEnv
    .authenticatedContext("admin_mixed", {
      email: "ShirivastavPooja7@gmail.com",
      email_verified: true,
    })
    .firestore();
  const teacherDb = testEnv.authenticatedContext(TEACHER_UID).firestore();
  const studentDb = testEnv.authenticatedContext(STUDENT_UID).firestore();

  await assertSucceeds(
    mixedAdminDb.collection("classes").doc("cls_10").set({
      name: "Class 10 - Science & Maths",
      teacherName: "Pooja Ma'am",
      scheduleSummary: "Mon-Sat 4 PM - 6 PM",
      timetableSummary: "Mon/Wed/Fri: Science | Tue/Thu/Sat: Maths",
      createdByUid: "admin_mixed",
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );

  await assertSucceeds(
    teacherDb.collection("classes").doc("cls_5").set({
      name: "Class 5 - All Subjects",
      teacherName: "Rahul Sir",
      scheduleSummary: "Mon-Fri 3 PM - 5 PM",
      createdByUid: TEACHER_UID,
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );

  await assertSucceeds(
    mixedAdminDb.collection("exams").doc("exam_1").set({
      title: "Unit Test 1",
      classId: "Class 10",
      subject: "Science",
      examDate: "15 Dec",
      timeSlot: "4 PM",
      maxMarks: 50,
      createdByUid: "admin_mixed",
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );

  await assertFails(
    studentDb.collection("exams").doc("exam_2").set({
      title: "Fake Exam",
      classId: "Class 10",
      subject: "Science",
      examDate: "15 Dec",
      timeSlot: "4 PM",
      maxMarks: 50,
      createdByUid: STUDENT_UID,
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );
});

test("Extended Student Profile & 50-Language Sync: owner updates tuition details, parents, addresses, and Bengali/Marathi code", async () => {
  await seedUsers();
  const studentDb = testEnv.authenticatedContext(STUDENT_UID).firestore();
  await assertSucceeds(
    studentDb.collection("users").doc(STUDENT_UID).update({
      preferredLanguage: "bn",
      shiftTiming: "Evening Batch (4:00 PM - 6:00 PM)",
      fatherName: "Rajesh Sharma",
      motherName: "Sunita Sharma",
      fatherPhone: "9811223344",
      motherPhone: "9811223355",
      permanentAddress: "House 12, Shakurpur, Delhi",
      correspondenceAddress: "House 12, Shakurpur, Delhi",
      tuitionTeacherName: "Pooja Ma'am",
      updatedAt: pastDate(500),
    })
  );
  // Cannot self-escalate role while updating profile
  await assertFails(
    studentDb.collection("users").doc(STUDENT_UID).update({
      preferredLanguage: "mr",
      role: "ADMIN",
      updatedAt: pastDate(400),
    })
  );
});

test("Academics Extensions: dynamic testCategories, categorized results with rank, syllabus, and achievements", async () => {
  await seedUsers();
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, {
      email: "shirivastavpooja7@gmail.com",
      email_verified: true,
    })
    .firestore();
  const studentDb = testEnv.authenticatedContext(STUDENT_UID).firestore();
  const otherStudentDb = testEnv.authenticatedContext(OTHER_STUDENT_UID).firestore();

  await assertSucceeds(
    adminDb.collection("testCategories").doc("cat_sunday").set({
      name: "Sunday Test",
      description: "Weekly Sunday assessment",
      classId: "Class 10",
      createdByUid: ADMIN_UID,
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );
  await assertSucceeds(studentDb.collection("testCategories").get());
  await assertFails(
    studentDb.collection("testCategories").doc("cat_hack").set({
      name: "Fake Test",
      createdByUid: STUDENT_UID,
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );

  await assertSucceeds(
    adminDb.collection("results").doc("res_1").set({
      studentId: STUDENT_UID,
      studentName: "Aarav Sharma",
      classId: "Class 10",
      examTitle: "Sunday Test #4",
      subject: "Mathematics",
      marksObtained: 48,
      maxMarks: 50,
      grade: "A+",
      testCategoryId: "cat_sunday",
      testCategoryName: "Sunday Test",
      examPeriod: "2026-12",
      rankPosition: 1,
      updatedByUid: ADMIN_UID,
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );

  await assertSucceeds(
    adminDb.collection("achievements").doc("ach_1").set({
      studentId: STUDENT_UID,
      studentName: "Aarav Sharma",
      classId: "Class 10",
      title: "1st Position in Sunday Maths Test",
      category: "TEST_TOPPER",
      description: "Scored 48/50 with neat presentation.",
      awardedDate: "2026-12-06",
      awardedByUid: ADMIN_UID,
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );
  await assertSucceeds(
    studentDb.collection("achievements").where("studentId", "==", STUDENT_UID).get()
  );
  await assertFails(otherStudentDb.collection("achievements").doc("ach_1").get());

  await assertSucceeds(
    adminDb.collection("syllabusItems").doc("syl_1").set({
      classId: "Class 10",
      subject: "Science",
      unitTitle: "Chapter 1: Chemical Reactions",
      topics: "Balanced equations, oxidation & reduction.",
      termLabel: "Term 1 (2026)",
      status: "IN_PROGRESS",
      updatedByUid: ADMIN_UID,
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );
  await assertSucceeds(studentDb.collection("syllabusItems").get());
});

test("Tuition Communication Complaints: student submits ACTIVE, PII isolated, admin resolves/closes", async () => {
  await seedUsers();
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, {
      email: "shirivastavpooja7@gmail.com",
      email_verified: true,
    })
    .firestore();
  const studentDb = testEnv.authenticatedContext(STUDENT_UID).firestore();
  const otherStudentDb = testEnv.authenticatedContext(OTHER_STUDENT_UID).firestore();

  await assertSucceeds(
    studentDb.collection("complaints").doc("cmp_1").set({
      studentId: STUDENT_UID,
      studentName: "Aarav Sharma",
      classId: "Class 10",
      category: "ATTENDANCE_PROBLEM",
      subject: "Marked absent on Monday",
      description: "I attended the evening shift on Monday.",
      status: "ACTIVE",
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );

  // Student cannot submit already RESOLVED
  await assertFails(
    studentDb.collection("complaints").doc("cmp_bad").set({
      studentId: STUDENT_UID,
      studentName: "Aarav Sharma",
      category: "APP_BUG",
      subject: "Bug",
      description: "Details",
      status: "RESOLVED",
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );

  await assertSucceeds(
    studentDb.collection("complaints").where("studentId", "==", STUDENT_UID).get()
  );
  await assertFails(otherStudentDb.collection("complaints").doc("cmp_1").get());
  await assertFails(studentDb.collection("complaints").get());

  // Admin replies & marks RESOLVED
  await assertSucceeds(
    adminDb.collection("complaints").doc("cmp_1").update({
      status: "RESOLVED",
      adminReply: "Attendance register updated to PRESENT.",
      repliedByName: "Pooja Admin",
      updatedAt: pastDate(500),
    })
  );
  // Student can mark CLOSED
  await assertSucceeds(
    studentDb.collection("complaints").doc("cmp_1").update({
      status: "CLOSED",
      updatedAt: pastDate(300),
    })
  );
});

test("Photo & Video Gallery, Tuition Diary Activities & Subject Teachers: Staff creates, Student reads only", async () => {
  await seedUsers();
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, {
      email: "shirivastavpooja7@gmail.com",
      email_verified: true,
    })
    .firestore();
  const studentDb = testEnv.authenticatedContext(STUDENT_UID).firestore();

  await assertSucceeds(
    adminDb.collection("galleryAlbums").doc("alb_1").set({
      title: "Annual Prize Ceremony 2026",
      description: "Top performers at Lakshya Academy",
      albumType: "PHOTO",
      createdByUid: ADMIN_UID,
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );
  await assertSucceeds(
    adminDb.collection("galleryItems").doc("item_1").set({
      albumId: "alb_1",
      mediaType: "PHOTO",
      title: "Science Topper Award",
      caption: "Class 10 winners",
      imageBase64: "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNk+M9QDwADhgGAWjR9awAAAABJRU5ErkJggg==",
      uploadedByUid: ADMIN_UID,
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );
  await assertSucceeds(studentDb.collection("galleryAlbums").get());
  await assertSucceeds(studentDb.collection("galleryItems").get());
  await assertFails(
    studentDb.collection("galleryAlbums").doc("alb_bad").set({
      title: "Unauthorized Album",
      albumType: "PHOTO",
      createdByUid: STUDENT_UID,
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );

  await assertSucceeds(
    adminDb.collection("diaryActivities").doc("act_1").set({
      classId: "Class 10",
      title: "Formula Revision Drill",
      description: "Completed Quadratic Equations worksheet in batch.",
      activityDate: "2026-12-07",
      category: "CLASS_ACTIVITY",
      createdByUid: ADMIN_UID,
      createdByName: "Pooja Admin",
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );
  await assertSucceeds(studentDb.collection("diaryActivities").get());

  await assertSucceeds(
    adminDb.collection("subjectTeachers").doc("st_1").set({
      name: "Pooja Ma'am",
      subject: "Science & Mathematics",
      classId: "Class 10",
      phone: "9811000001",
      email: "shirivastavpooja7@gmail.com",
      isPrimaryTuitionTeacher: true,
      shiftTiming: "Evening 4 PM - 6 PM",
      updatedByUid: ADMIN_UID,
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );
  await assertSucceeds(studentDb.collection("subjectTeachers").get());
});


