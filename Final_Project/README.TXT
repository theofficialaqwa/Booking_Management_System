------------------------------------------------------------------------
CSC435 Object-Oriented Programming - Java GUI Mini Project
------------------------------------------------------------------------

PROJECT TITLE:
Transylvania's Hotel - Booking Management System

PURPOSE OF PROJECT:
A hotel front-desk system in Java Swing. It books a guest into a room,
prints an itemised receipt, allows the admin to change room rates and edit
guests, and reports room occupancy and sales. The topic and the arithmetic
come from our earlier console project (csc404-group_assignment.cpp); this
version re-writes it with objects and a graphical interface, as the OOP
brief asks.

VERSION or DATE:
2.1 - 11 December 2026

AUTHORS:
(put the group members' names and student numbers here)

HOW TO START THIS PROJECT:
BlueJ: open the "Final_Project" folder as a project, right-click
MainFrame and choose "void main(String[] args)".

Command line, from this folder:
    javac *.java
    java MainFrame

PLATFORM:
Java Swing (JFrame, JPanel, JButton, JLabel, JTextField, JCheckBox,
JRadioButton, JComboBox, JScrollPane, JList, JTextArea, JMenu).
No outside library is used, so the program runs on any machine with a JDK.

USER INSTRUCTIONS:
The window shows one screen at a time. Every screen has a "back" button
that returns to the screen it came from, so the whole system is reached
from Home without a tab bar.

  Home              hotel banner and address, a spotlight showing one room
                    type at random (photo, price, rooms available), and a
                    column of buttons that changes depending on whether a
                    guest is signed in.
  room availability a floor plan per floor. Green = free, red = booked.
                    Click a free room to hold it and open the registration
                    form with that room type already chosen. Hover a room
                    to see its type, rate and floor.
  register /        the booking form: identity card, name, number of days,
  check-in          check-in date (dd/mm/yyyy, blank = today, or pick the day
                    from the calendar button), room type and an optional
                    breakfast add-on (RM25 per day). The description on the
                    right shows rate, rooms, available and booked counts and
                    a live estimate of the total. Registering shows a receipt
                    and enables "Save receipt as PDF".
  check-out         type the guest's identity card and press submit (or
                    Enter). The receipt appears, then choose Cash or Card
                    and confirm. The room is freed and the sale is kept, so
                    the report does not forget it.
  my stay           shown after a guest signs in or signs up: the current
                    stay, pay-by Cash/Card, and a check-out button.
  sign in /         one door for guests and staff. Guests sign in with the
  sign up           identity card they registered; staff sign in with the
                    admin username. Signing up makes the guest a Member.
  admin menu        three cards, each opening an admin screen:
                      ROOM DATA        change the price of a room type
                      CUSTOMER DATA    search a guest and edit IC, name,
                                       days, check-in date or room type,
                                       or cancel the booking (the room is
                                       freed and no sale is recorded)
                      REPORT SUMMARY   five reports, each exportable as PDF

Saving happens by itself: every check-in, check-out, price change, guest
edit and sign-up writes the text files immediately, and closing the window
saves once more. The File menu can still be used by hand:
  Save now (Ctrl+S) writes the data files.
  Save and exit      writes the data files and closes the program.
The Help menu has "About".

CLASSES:
  MainFrame         the JFrame: builds every screen, switches between them
                    with a CardLayout, holds the signed-in account and the
                    menu bar
  Screen            (abstract) the base class of every screen: colours,
                    fonts, the "back" button, message dialogs, the form
                    field builder and the photo loader
  HomeScreen        hotel information, spotlight and navigation buttons
  AvailabilityScreen floor plan with a room button per room
  RegisterScreen    the booking form
  CheckOutScreen    receipt, payment method and check-out
  MyStayScreen      the signed-in guest's current stay
  SignInScreen      one sign-in form for guests and staff
  SignUpScreen      creates a Member account
  AdminMenuScreen   the three admin cards
  RoomDataScreen    change the price of a room type (admin)
  CustomerDataScreen search and edit a checked-in guest (admin)
  SummaryScreen     choose one of the five reports and export it (admin)

  Hotel             the model: arrays of Room, Customer and Sale
  Room              floor, room number, type, price, booked flag
  Customer          (abstract) IC number, name, room, nights, check-in
                    date, breakfast, subtotal(), discount(), calcTotal()
  Member            extends Customer - 10% discount
  NonMember         extends Customer - no discount
  Sale              one completed booking, with the amount frozen at checkout
  Account           one member account: IC, name, salted SHA-256 password hash
  AccountManager    the account list, sign-in and sign-up, saves accounts.csv
  Admin             the staff user name and password check
  IdentityCard      validates and formats the 12-digit identity card number
  DataManager       reading and writing the text files
  Receipts          builds the receipt text for one guest
  ReportBuilder     builds the five report texts
  RoomPhotos        loads the room photo for a room type
  PdfWriter         writes a receipt or a report as a PDF file

DATA FILES (written in this folder):
  hotel_database.csv   the guests who are staying now, one row per guest:
                       floor, room, IC, name, nights, total, room type,
                       (unused feedback column), customer type, breakfast,
                       check-in date
  sales_history.csv    the guests who have already checked out, including
                       payment method and the date of the sale
  hotel_prices.csv     the room rates, so a price edited in Room data is
                       still there after the program restarts
  accounts.csv         the member accounts (IC, name, salt, hash). Passwords
                       are never stored in plain text.

If the files are missing the program simply starts with an empty hotel; the
first save creates them. Loading order is prices, then bookings, then sales,
because Customer.calcTotal() is price x nights. Older files with fewer
columns still load: the missing columns take their default value.

INHERITANCE AND POLYMORPHISM:
Customer is an abstract class holding everything both kinds of guest share.
Member and NonMember extend it and add no fields at all - they only answer two
questions: discountRate() and getCustomerType(). calcTotal() is written once in
Customer as subtotal - discount, and it calls discountRate(), so the same call
gives RM216 for a member and RM240 for a walk-in on the same room. Hotel keeps
them in one Customer[] array and never checks which one it has; the JVM decides
at run time. The check-in form's price estimate goes through the same method, so
the estimate and the real booking can never disagree.
Screen is the other abstract class: every screen inherits its colours, fonts
and helpers, so the screens look the same without repeating that code.

HOW THE FILES ARE WRITTEN:
Each file is written to name.csv.tmp first and then renamed over the real file.
FileWriter alone empties the real file the moment it opens it, so a crash halfway
through a save would leave a half-written file with the old data already gone.
With the rename, a file is either the old version or the new one, never half of
each. Values containing a comma are quoted, so a name like "Aqwa, Jr." cannot
shift the columns after it.

PRINTING AND PDF:
There is no print dialog, because the machine at the presentation may not have a
printer set up. Instead the output screens write a real PDF file: PdfWriter
builds the file itself (header, objects, xref table, Courier text, page breaks,
"Page x of y"), so no outside library has to be installed.

ROOM PHOTOS:
One JPG per room type in the images folder, named from the type with spaces
turned into underscores (see images/README.md). Until a picture exists the
screen shows a grey block that names the file it is waiting for.

WHY CHECKOUT ASKS FOR THE IC NUMBER FIRST:
With 36 rooms the list of checked-in guests gets crowded, and the cashier
already knows who is standing at the desk. So the screen asks for the 12-digit
IC number, validates it, and only loads the one matching booking. A wrong
length, letters, or an IC that is not checked in are each refused with their own
message, and the confirm button stays disabled until a real guest is found.

WHY THE SALES FILE EXISTS:
check-out frees the room and removes the customer from the active list. If the
sale were not recorded separately, every guest who left would disappear from
the sales report. Sale copies the amount at that moment, so later price edits
in Room data cannot change money that has already been collected.
