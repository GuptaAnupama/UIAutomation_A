import boto3
import sys
from email.mime.multipart import MIMEMultipart
from email.mime.text import MIMEText
from email.mime.base import MIMEBase
from email import encoders

def send_email_with_attachment(sender, recipient, subject, body_text, attachment_path):
    # Create a new SES resource
    ses = boto3.client('ses')

    # Create the email
    msg = MIMEMultipart()
    msg['From'] = sender
    msg['To'] = recipient
    msg['Subject'] = subject

    # Attach the body text
    body = MIMEText(body_text, 'plain')
    msg.attach(body)

    # Attach the HTML file
    with open(attachment_path, 'r') as file:
        attachment = MIMEText(file.read(), 'html')
        attachment.add_header('Content-Disposition', 'attachment', filename='report.html')
        msg.attach(attachment)

    # Convert the message to a string
    email_string = msg.as_string()

    # Send the email
    response = ses.send_raw_email(
        Source=sender,
        Destinations=[recipient],
        RawMessage={
            'Data': email_string
        }
    )

    return response

if __name__ == "__main__":
    sender = sys.argv[1]
    recipient = sys.argv[2]
    subject = sys.argv[3]
    body_text = sys.argv[4]
    attachment_path = sys.argv[5]

    response = send_email_with_attachment(sender, recipient, subject, body_text, attachment_path)
    print("Email sent! Message ID:", response['MessageId'])