const functions = require('firebase-functions');
const admin = require('firebase-admin');
const nodemailer = require('nodemailer');
admin.initializeApp();
// Function to send email to the user
exports.sendApprovalEmail = functions.firestore
    .document('pending_users/{userId}')
    .onUpdate((change, context) => {
        // Get the updated document data
        const newValue = change.after.data();
        const email = newValue.email;
        const status = newValue.status;

        // If status is approved, send an email
        if (status === 'approved') {
            return sendApprovalEmail(email);
        }
        return null;
    });

// Function to send the approval email
function sendApprovalEmail(email) {
    const transporter = nodemailer.createTransport({
        service: 'gmail', // You can use other services like SendGrid, Mailgun, etc.
        auth: {
            user: 'talalrashid508@gmail.com', // Replace with your email
            pass: '#Talal2002'  // Replace with your email password or app password
        }
    });

    const mailOptions = {
        from: 'your-email@gmail.com',
        to: email,
        subject: 'Your Account Has Been Approved',
        text: 'Congratulations! Your account has been approved by the admin. You can now log in to the app.'
    };

    return transporter.sendMail(mailOptions)
        .then(() => {
            console.log('Approval email sent to:', email);
        })
        .catch((error) => {
            console.error('Error sending email:', error);
        });
}
