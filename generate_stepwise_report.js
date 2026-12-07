const fs = require('fs');
const path = require('path');
const {
  Document,
  Packer,
  Paragraph,
  TextRun,
  AlignmentType,
  Footer,
  PageNumber
} = require('docx');

function readProjectFile(relativePath) {
  return fs.readFileSync(path.join(__dirname, relativePath), 'utf8').replace(/\r\n/g, '\n').trimEnd();
}

function createTitle(text) {
  return new Paragraph({
    alignment: AlignmentType.CENTER,
    spacing: { before: 120, after: 280 },
    children: [
      new TextRun({
        text,
        font: 'Arial',
        size: 28, // 14pt bold matching PDF title
        bold: true,
        color: '000000'
      })
    ]
  });
}

function createStepHeading(text) {
  return new Paragraph({
    spacing: { before: 260, after: 120 },
    keepNext: true,
    children: [
      new TextRun({
        text,
        font: 'Arial',
        size: 32, // 16pt bold matching "Step 1:", "Step 2:" in PDF
        bold: true,
        color: '000000'
      })
    ]
  });
}

function createSubItemHeading(prefixNum, fileName, conceptTag) {
  return new Paragraph({
    spacing: { before: 220, after: 80 },
    keepNext: true,
    children: [
      new TextRun({
        text: `${prefixNum}. `,
        font: 'Arial',
        size: 24,
        bold: true,
        color: '000000'
      }),
      new TextRun({
        text: fileName,
        font: 'Consolas',
        size: 23,
        bold: true,
        color: '000000'
      }),
      new TextRun({
        text: ` (${conceptTag})`,
        font: 'Arial',
        size: 24,
        bold: true,
        color: '000000'
      })
    ]
  });
}

function createNumberedBoldItem(num, boldText, descText) {
  const paras = [
    new Paragraph({
      spacing: { before: 120, after: 60 },
      indent: { left: 360 },
      children: [
        new TextRun({
          text: `${num}.  `,
          font: 'Arial',
          size: 22,
          bold: true,
          color: '000000'
        }),
        new TextRun({
          text: boldText,
          font: 'Arial',
          size: 22,
          bold: true,
          color: '000000'
        })
      ]
    })
  ];
  if (descText) {
    paras.push(
      new Paragraph({
        spacing: { before: 20, after: 80 },
        children: [
          new TextRun({
            text: descText,
            font: 'Arial',
            size: 21,
            bold: true,
            color: '1A202C'
          })
        ]
      })
    );
  }
  return paras;
}

function createNumberedStep(num, parts) {
  return new Paragraph({
    spacing: { before: 50, after: 50 },
    indent: { left: 420, hanging: 240 },
    children: [
      new TextRun({
        text: `${num}. `,
        font: 'Arial',
        size: 21,
        color: '000000'
      }),
      ...parts.map(p =>
        new TextRun({
          text: p.text,
          font: p.mono ? 'Consolas' : 'Arial',
          size: p.mono ? 20 : 21,
          bold: Boolean(p.bold),
          italics: Boolean(p.italics),
          color: p.color || '000000'
        })
      )
    ]
  });
}

function createPlainParagraph(text, spacingAfter = 100) {
  return new Paragraph({
    spacing: { before: 40, after: spacingAfter },
    children: [
      new TextRun({
        text,
        font: 'Arial',
        size: 21,
        color: '000000'
      })
    ]
  });
}

function createCodeParagraphs(code) {
  const lines = code.split('\n');
  return lines.map((line, idx) => {
    const trimmed = line.trim();
    const isComment = trimmed.startsWith('//') || trimmed.startsWith('/*') || trimmed.startsWith('*') || trimmed.startsWith('--');
    return new Paragraph({
      spacing: {
        before: idx === 0 ? 40 : 0,
        after: idx === lines.length - 1 ? 140 : 0,
        line: 240
      },
      children: [
        new TextRun({
          text: line.length === 0 ? ' ' : line,
          font: 'Consolas',
          size: 19, // 9.5pt clean code font matching PDF
          color: isComment ? '007A33' : '000000',
          bold: isComment
        })
      ]
    });
  });
}

const javaFiles = [
  { file: 'src/Priority.java', name: 'Priority.java', tag: 'Enumeration' },
  { file: 'src/Status.java', name: 'Status.java', tag: 'Enumeration' },
  { file: 'src/ComplaintNotFoundException.java', name: 'ComplaintNotFoundException.java', tag: 'Custom Exception Handling' },
  { file: 'src/Trackable.java', name: 'Trackable.java', tag: 'Abstraction - Interface' },
  { file: 'src/Complaint.java', name: 'Complaint.java', tag: 'Encapsulation & Interface Implementation' },
  { file: 'src/User.java', name: 'User.java', tag: 'Abstraction - Base Class' },
  { file: 'src/Customer.java', name: 'Customer.java', tag: 'Inheritance & Polymorphism' },
  { file: 'src/Admin.java', name: 'Admin.java', tag: 'Inheritance & Polymorphism' },
  { file: 'src/ComplaintService.java', name: 'ComplaintService.java', tag: 'Collections Framework & Business Logic' },
  { file: 'src/ComplaintGUI.java', name: 'ComplaintGUI.java', tag: 'Java Swing Desktop GUI' },
  { file: 'src/Main.java', name: 'Main.java', tag: 'GUI Launcher & Console Menu Entry Point' }
];

const schemaSql = readProjectFile('schema.sql');

const sampleConsoleOutput = `===== COMPLAINT REGISTRATION AND TRACKING SYSTEM =====

1. Register as Customer
2. Login
3. Exit
Enter choice: 1
Enter name: dinesh
Enter password: dinesh123
Registration successful. Please login.

1. Register as Customer
2. Login
3. Exit
Enter choice: 2
Username: dinesh
Password: dinesh123

Welcome, dinesh [CUSTOMER]

1. File a Complaint
2. Track Complaint by ID
3. View My Complaints
4. Logout
Enter choice: 1
Category (Billing/Service/Product/Other): Service
Description: Internet connection is down since two days
Priority (LOW/MEDIUM/HIGH): HIGH
Complaint registered successfully! Your Complaint ID is 1001

1. File a Complaint
2. Track Complaint by ID
3. View My Complaints
4. Logout
Enter choice: 2
Enter Complaint ID: 9999
No complaint found with ID: 9999

1. File a Complaint
2. Track Complaint by ID
3. View My Complaints
4. Logout
Enter choice: 4

1. Register as Customer
2. Login
3. Exit
Enter choice: 2
Username: admin
Password: admin123

Welcome, admin [ADMIN]

1. View All Complaints
2. Update Complaint Status
3. Summary Report
4. Logout
Enter choice: 2
Enter Complaint ID: 1001
New status (REGISTERED/IN_PROGRESS/RESOLVED): IN_PROGRESS
Remarks: Technician assigned
Complaint updated successfully.

1. View All Complaints
2. Update Complaint Status
3. Summary Report
4. Logout
Enter choice: 3

--- Summary Report ---
Total : 1
REGISTERED : 0
IN_PROGRESS : 1
RESOLVED : 0`;

const children = [
  // Header Title matching attached PDF format
  createTitle('Complaint Registration and Tracking System (Java + OOPs + Swing GUI)'),

  // Step 1
  createStepHeading('Step 1: Required Software'),
  ...createNumberedBoldItem(
    1,
    'Eclipse IDE (for Java Developers)',
    'Used to write, organize, compile, and execute the Java OOP and Swing GUI application.'
  ),
  ...createNumberedBoldItem(
    2,
    'Java Development Kit (JDK 17)',
    'Provides the Java compiler (javac), JVM runtime (java), Collections Framework, and javax.swing GUI package.'
  ),
  ...createNumberedBoldItem(
    3,
    'SQLite / Node.js 22+ (Optional for Web & Persistent Database Mode)',
    'Used to store users and complaints in complaints.db via schema.sql and serve the web portal.'
  ),

  // Step 2
  createStepHeading('Step 2: Create the Database & Tables (SQLite Schema)'),
  createPlainParagraph('Run the following SQL statements (stored in schema.sql) to create the users and complaints tables and seed initial sample records:'),
  ...createCodeParagraphs(schemaSql),

  // Step 3
  createStepHeading('Step 3: Set Up the Project in Eclipse'),
  createNumberedStep(1, [
    { text: 'In Eclipse, go to ' },
    { text: 'File > Open Projects from File System...', bold: true },
    { text: ' (or ' },
    { text: 'File > Import > General > Existing Projects into Workspace', bold: true },
    { text: ').' }
  ]),
  createNumberedStep(2, [
    { text: 'Click ' },
    { text: 'Browse...', bold: true },
    { text: ' and select the ' },
    { text: 'ComplaintTrackingGUI', mono: true },
    { text: ' folder inside your Eclipse workspace (or ' },
    { text: 'd:\\JAVA', mono: true },
    { text: '), then click ' },
    { text: 'Finish', bold: true },
    { text: '.' }
  ]),
  createNumberedStep(3, [
    { text: 'If creating a new project manually: go to ' },
    { text: 'File > New > Java Project', bold: true },
    { text: ', name it ' },
    { text: 'ComplaintTrackingGUI', mono: true },
    { text: ', select ' },
    { text: 'JavaSE-17', bold: true },
    { text: ', and click ' },
    { text: "Don't Create", bold: true, italics: true },
    { text: ' if prompted for ' },
    { text: 'module-info.java', mono: true },
    { text: '.' }
  ]),
  createNumberedStep(4, [
    { text: 'Right-click ' },
    { text: 'ComplaintTrackingGUI', mono: true },
    { text: ' in ' },
    { text: 'Package Explorer > Properties > Java Build Path > Libraries', bold: true },
    { text: ' to verify ' },
    { text: 'JRE System Library [JavaSE-17]', bold: true },
    { text: ' is attached, then click ' },
    { text: 'Apply and Close', bold: true },
    { text: '.' }
  ]),
  createNumberedStep(5, [
    { text: 'Right-click ' },
    { text: 'Main.java', mono: true },
    { text: ' (or ' },
    { text: 'ComplaintGUI.java', mono: true },
    { text: ') > ' },
    { text: 'Run As > Java Application', bold: true },
    { text: ' to launch the Swing GUI (pass ' },
    { text: '--cli', mono: true },
    { text: ' in Arguments for console mode).' }
  ]),

  // Step 4
  createStepHeading('Step 4: Step-by-Step Java Programs (Inside src)'),
  createPlainParagraph('Right-click the src folder and create each class, interface, or enum via New > Class / Interface / Enum.'),

  ...javaFiles.flatMap((entry, idx) => {
    const code = readProjectFile(entry.file);
    return [
      createSubItemHeading(idx + 1, entry.name, entry.tag),
      ...createCodeParagraphs(code)
    ];
  }),

  // Step 5
  createStepHeading('Step 5: Application Execution & Sample Output'),
  createPlainParagraph('1. Desktop Swing GUI Output (Default Run via Main.java / ComplaintGUI.java):'),
  createNumberedStep(1, [{ text: 'Login & Registration View: ', bold: true }, { text: 'Allows new customer registration, credential authentication, and 1-click demo login (Dinesh, Ram, Sita, Admin).' }]),
  createNumberedStep(2, [{ text: 'Customer Dashboard: ', bold: true }, { text: 'Allows filing complaints with Category, Priority enum, and Description; tracking any complaint ID with a 3-step visual progress bar; and viewing personal complaints in a color-coded table.' }]),
  createNumberedStep(3, [{ text: 'Admin Dashboard: ', bold: true }, { text: 'Displays live KPI counts (Total, REGISTERED, IN_PROGRESS, RESOLVED), search/status filters, status & remarks updater, and Summary Report dialog.' }]),
  createPlainParagraph('2. Console Mode Output (Run Main.java with --cli argument):', 60),
  ...createCodeParagraphs(sampleConsoleOutput)
];

const doc = new Document({
  sections: [
    {
      properties: {
        page: {
          margin: { top: 1080, right: 1080, bottom: 1080, left: 1080 } // 0.75 inch clean margin
        }
      },
      footers: {
        default: new Footer({
          children: [
            new Paragraph({
              alignment: AlignmentType.RIGHT,
              children: [
                new TextRun({
                  text: 'Complaint Registration and Tracking System (Java + OOPs + Swing GUI)   |   Page ',
                  font: 'Arial',
                  size: 16,
                  color: '555555'
                }),
                new TextRun({
                  children: [PageNumber.CURRENT],
                  font: 'Arial',
                  size: 16,
                  bold: true,
                  color: '000000'
                })
              ]
            })
          ]
        })
      },
      children
    }
  ]
});

const outputPath = path.join(__dirname, 'Complaint_Registration_System_Project_Report.docx');

Packer.toBuffer(doc).then(buffer => {
  fs.writeFileSync(outputPath, buffer);
  console.log('Successfully created Word report at: ' + outputPath);
  console.log('File size (bytes): ' + buffer.length);
});
