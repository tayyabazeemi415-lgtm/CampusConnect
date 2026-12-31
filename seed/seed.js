const { initializeApp, cert } = require('firebase-admin/app');
const { getAuth } = require('firebase-admin/auth');
const { getFirestore } = require('firebase-admin/firestore');
initializeApp({ credential: cert(require('./serviceAccountKey.json')) });
const auth = getAuth(), db = getFirestore();
const password = process.env.SEED_PASSWORD;
if (!password) throw new Error('Set SEED_PASSWORD (6+ characters)');

const list = s => s.split('|');
const names = list('Ayesha Khan|Bilal Ahmed|Sana Tariq|Usman Ali|Hira Malik|Hamza Raza|Maryam Noor|Ali Hassan|Zainab Iqbal|Saad Mehmood');
const codes = list('CS101|CS102|CS201|CS202|CS301|CS302|CS303|CS401|MT101|EN101');
const courseNames = list('Programming Fundamentals|Object Oriented Programming|Data Structures|Database Systems|Operating Systems|Computer Networks|Software Engineering|Artificial Intelligence|Calculus|English Composition');
const data = {
  posts: list('Study group for midterms|Lab 3 deadline moved|Need help with pointers|SQL practice session|Scheduling algorithms discussion|Networking lab tips|SRS template advice|AI project ideas|Calculus revision plan|Essay peer review'),
  comments: list('Count me in|Thanks for the update|Try drawing the memory|I can join on Friday|Round robin confused me too|Check the cable order first|Use the IEEE outline|A chatbot would be fun|Start with limits|I can review yours'),
  resources: list('Loops notes|OOP past paper|Linked list summary|Normalization notes|Deadlock summary|Subnetting notes|UML past paper|Search algorithms notes|Integration formula sheet|Essay structure summary'),
  questions: list('When to use a do-while loop?|Abstract class or interface?|How to reverse a linked list?|What is third normal form?|How does paging work?|TCP and UDP difference?|What is a use case?|How does A star search work?|When to use integration by parts?|How to write a thesis statement?'),
  answers: list('When the body must run once|Interfaces define a contract|Keep previous, current and next|No transitive dependencies|Memory splits into fixed frames|TCP is reliable, UDP is faster|A goal an actor achieves|It adds cost and heuristic|When integrating a product|State your claim in one sentence'),
  issues: list('Lifts crowded at peak hours|Lab 2 internet drops|Library seats short during exams|Bus arrives late|Water cooler broken|Projector not working|Printer often out of paper|Parking space is limited|Classroom AC not cooling|Portal is slow at registration'),
};
const pick = (a, i) => a[i % a.length];

(async () => {
  const uids = [];
  for (let i = 0; i < 10; i++) {
    const email = `cctest${i}@student.umt.edu.pk`;
    const user = await auth.getUserByEmail(email).catch(() =>
      auth.createUser({ email, password, displayName: names[i], emailVerified: true }));
    uids.push(user.uid);
    await db.doc(`users/${user.uid}`).set({ name: names[i], email, role: i ? 'student' : 'admin', program: 'BSCS', semester: String(i % 8 + 1) });
    await db.doc(`courses/${codes[i]}`).set({ title: codes[i], body: courseNames[i], authorId: uids[0], authorName: names[0], createdAt: Date.now() - i });
  }
  const parent = { comments: 'posts', answers: 'questions' };
  for (const [col, titles] of Object.entries(data)) {
    for (let i = 0; i < titles.length; i++) {
      const item = { title: titles[i], authorId: uids[i], authorName: names[i], createdAt: Date.now() - i * 3600000 };
      if (parent[col]) item.parentId = `seed${i}`;
      else item.body = `${titles[i]}. Added as sample data for testing.`;
      if (['posts', 'resources', 'questions'].includes(col)) item.course = codes[i];
      if (col === 'posts') item.type = pick(['Discussion', 'Announcement', 'Help'], i);
      if (col === 'resources') Object.assign(item, { type: pick(['Notes', 'Past paper', 'Summary'], i), link: `https://example.com/file${i}` });
      if (col === 'questions') item.status = pick(['Open', 'Solved'], i);
      if (col === 'issues') Object.assign(item, { category: pick(['Facilities', 'IT', 'Library', 'Transport'], i), status: pick(['Open', 'In progress', 'Resolved'], i) });
      await db.doc(`${col}/seed${i}`).set(item);
    }
  }
  console.log('Seeded. Admin: cctest0@student.umt.edu.pk');
})();
