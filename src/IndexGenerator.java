import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.awt.Desktop;

public class IndexGenerator {

    public static void createAndOpenIndex() {
        String htmlContent = """
            <!DOCTYPE html>
            <html lang="th">
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>Serene Booking - Your Next Stay</title>
                <link rel="preconnect" href="https://fonts.googleapis.com">
                <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
                <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@300;400;600;700&display=swap" rel="stylesheet">
                <style>
                    :root {
                        --primary-color: #0d2c54; --secondary-color: #1e5f74; --accent-color: #fcdab7;
                        --background-color: #f7f9fb; --text-color: #333; --light-text-color: #f1f1f1;
                        --success-color: #28a745; --danger-color: #dc3545; --border-radius: 12px;
                        --shadow: 0 10px 20px rgba(0,0,0,0.08);
                    }
                    * { box-sizing: border-box; }
                    body { font-family: 'Poppins', 'Segoe UI', sans-serif; background-color: var(--background-color); color: var(--text-color); margin: 0; line-height: 1.6; }
                    .header { background: var(--primary-color); color: var(--light-text-color); padding: 1rem 2rem; text-align: center; font-size: 1.5rem; font-weight: 600; }
                    .hero { background-image: linear-gradient(rgba(13, 44, 84, 0.7), rgba(13, 44, 84, 0.7)), url('https://images.unsplash.com/photo-1566073771259-6a8506099945?q=80&w=2070&auto=format&fit=crop'); background-size: cover; background-position: center; padding: 4rem 2rem; text-align: center; color: white; }
                    .hero h1 { font-size: 2.5rem; margin-bottom: 0.5rem; }
                    .hero p { font-size: 1.2rem; font-weight: 300; }
                    .container { max-width: 1400px; margin: 2rem auto; padding: 0 2rem; }
                    .view-header { text-align: center; margin-bottom: 2.5rem; }
                    .view-header h2 { font-size: 2rem; color: var(--primary-color); }
                    .view-header .breadcrumb { color: #777; }
                    .grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(320px, 1fr)); gap: 25px; }
                    .floor-header { grid-column: 1 / -1; font-size: 1.5rem; font-weight: 600; color: var(--primary-color); margin-top: 2rem; margin-bottom: 1rem; padding-bottom: 0.5rem; border-bottom: 2px solid var(--secondary-color); }
                    .card { background: white; border-radius: var(--border-radius); box-shadow: var(--shadow); overflow: hidden; cursor: pointer; transition: all 0.3s ease; display: flex; flex-direction: column; }
                    .card:hover { transform: translateY(-8px); box-shadow: 0 15px 25px rgba(0,0,0,0.12); }
                    /* (ใหม่) CSS สำหรับรูปภาพ */
                    .card .card-image {
                        height: 200px;
                        width: 100%;
                        display: block;
                        object-fit: cover; /* ทำให้รูปภาพพอดีกับการ์ดโดยไม่เสียสัดส่วน */
                    }
                    .card .card-content { padding: 1.5rem; flex-grow: 1; }
                    .card h3 { margin: 0 0 0.5rem 0; color: var(--primary-color); }
                    .card p { margin: 0.25rem 0; color: #555; }
                    .card .price { font-weight: 600; color: var(--secondary-color); font-size: 1.1rem; }
                    .hidden { display: none; }
                    .back-button { margin-bottom: 20px; padding: 10px 20px; background: var(--secondary-color); color: white; border: none; border-radius: 8px; cursor: pointer; font-size: 1rem; transition: background 0.2s; }
                    .back-button:hover { background: var(--primary-color); }
                    #calendar-wrapper { background: white; padding: 2rem; border-radius: var(--border-radius); box-shadow: var(--shadow); }
                    .calendar-header { display: flex; justify-content: space-between; align-items: center; padding: 0 1rem; }
                    .calendar-header button { background: none; border: none; font-size: 1.5rem; cursor: pointer; color: var(--primary-color); }
                    .calendar-grid { display: grid; grid-template-columns: repeat(7, 1fr); gap: 10px; text-align: center; }
                    .calendar-day, .calendar-day-name { padding: 15px 0; border-radius: 8px; }
                    .calendar-day-name { font-weight: 600; color: var(--secondary-color); }
                    .calendar-day.not-in-month { visibility: hidden; }
                    .calendar-day.booked { background: var(--danger-color); color: white; text-decoration: line-through; cursor: not-allowed; }
                    .calendar-day.available { background: var(--success-color); color: white; cursor: pointer; transition: background 0.2s; }
                    .calendar-day.available:hover { background: #218838; }
                </style>
            </head>
            <body>
                <header class="header">Serene Booking</header>
                <div class="hero">
                    <h1>ค้นหาการพักผ่อนครั้งต่อไปของคุณ</h1>
                    <p>เลือกดูโรงแรมคุณภาพเยี่ยมที่เราคัดสรรมาเพื่อคุณ</p>
                </div>
                <main class="container">
                    <div id="hotel-view" class="hidden">
                        <div class="view-header"><h2>เลือกโรงแรมของคุณ</h2></div>
                        <div id="hotel-grid" class="grid"></div>
                    </div>
                    <div id="room-view" class="hidden">
                        <button id="back-to-hotels" class="back-button">&larr; กลับ</button>
                        <div class="view-header"><h2 id="room-view-header"></h2><p class="breadcrumb">หน้าหลัก / โรงแรม</p></div>
                        <div id="room-grid" class="grid"></div>
                    </div>
                    <div id="calendar-view" class="hidden">
                        <button id="back-to-rooms" class="back-button">&larr; กลับ</button>
                        <div class="view-header"><h2 id="calendar-view-header"></h2><p class="breadcrumb" id="calendar-view-subheader"></p></div>
                        <div id="calendar-wrapper">
                            <div class="calendar-header"><button id="prev-month">&lt;</button><h2 id="month-year"></h2><button id="next-month">&gt;</button></div>
                            <div class="calendar-grid" id="day-names"></div>
                            <div class="calendar-grid" id="calendar-days"></div>
                        </div>
                    </div>
                </main>
                <script>
                    let appState = { hotels: [], rooms: [], currentHotelName: null, currentRoom: null, currentDate: new Date() };
                    const views = { hotel: document.getElementById('hotel-view'), room: document.getElementById('room-view'), calendar: document.getElementById('calendar-view') };
                    async function handleRouteChange() { /* ... โค้ดส่วนนี้เหมือนเดิม ... */ const hash = window.location.hash.substring(1); const params = new URLSearchParams(hash); const hotelName = params.get('hotel'); const roomFloor = params.get('floor'); const roomNumber = params.get('room'); Object.values(views).forEach(view => view.classList.add('hidden')); if (hotelName && roomFloor && roomNumber) { await displayCalendarView(hotelName, parseInt(roomFloor), parseInt(roomNumber)); } else if (hotelName) { await displayRoomView(hotelName); } else { await displayHotelView(); } }
                    
                    async function displayHotelView() {
                        const grid = document.getElementById('hotel-grid');
                        grid.innerHTML = 'Loading...';
                        views.hotel.classList.remove('hidden');
                        const response = await fetch('http://localhost:8080/api/hotels');
                        appState.hotels = await response.json();
                        grid.innerHTML = '';
                        appState.hotels.forEach(hotel => {
                            // (ใหม่) สร้างการ์ดโรงแรมพร้อมรูปภาพ
                            const card = createCard(
                                `<img src="${hotel.imageUrl}" class="card-image" alt="Image of ${hotel.name}">
                                 <div class="card-content"><h3>${hotel.name}</h3><p>จำนวนชั้น: ${hotel.floors}</p><p>ห้องต่อชั้น: ${hotel.roomsPerFloor}</p></div>`,
                                () => { window.location.hash = `hotel=${encodeURIComponent(hotel.name)}`; }
                            );
                            grid.appendChild(card);
                        });
                    }
                    
                    async function displayRoomView(hotelName) {
                        document.getElementById('room-view-header').textContent = `ห้องพักใน ${hotelName}`;
                        const grid = document.getElementById('room-grid');
                        grid.innerHTML = 'Loading...';
                        views.room.classList.remove('hidden');
                        appState.currentHotelName = hotelName;
                        const response = await fetch(`http://localhost:8080/api/hotel-details/${encodeURIComponent(hotelName)}/rooms`);
                        appState.rooms = await response.json();
                        grid.innerHTML = '';
                        const roomsByFloor = appState.rooms.reduce((acc, room) => { const floor = room.floor; if (!acc[floor]) acc[floor] = []; acc[floor].push(room); return acc; }, {});
                        const sortedFloors = Object.keys(roomsByFloor).sort((a, b) => b - a);
                        sortedFloors.forEach(floor => {
                            const floorHeader = document.createElement('h3');
                            floorHeader.className = 'floor-header';
                            floorHeader.textContent = `ชั้น ${floor}`;
                            grid.appendChild(floorHeader);
                            roomsByFloor[floor].forEach(room => {
                                // (ใหม่) สร้างการ์ดห้องพักพร้อมรูปภาพ
                                const card = createCard(
                                    `<img src="${room.imageUrl}" class="card-image" alt="Image of a ${room.type} room">
                                     <div class="card-content"><h3>ห้อง ${room.number}</h3><p>ประเภท: ${room.type}</p><p class="price">฿${room.price.toFixed(2)} / คืน</p></div>`,
                                    () => { window.location.hash = `hotel=${encodeURIComponent(hotelName)}&floor=${room.floor}&room=${room.number}`; }
                                );
                                grid.appendChild(card);
                            });
                        });
                    }
                    
                    async function displayCalendarView(hotelName, floor, roomNumber) { /* ... โค้ดส่วนนี้เหมือนเดิม ... */ appState.currentHotelName = hotelName; appState.currentRoom = { floor, number: roomNumber }; document.getElementById('calendar-view-header').textContent = `สถานะการจอง: ห้อง ${roomNumber}`; document.getElementById('calendar-view-subheader').textContent = `โรงแรม ${hotelName} (ชั้น ${floor})`; views.calendar.classList.remove('hidden'); await renderCalendar(appState.currentDate); }
                    async function renderCalendar(date) { /* ... โค้ดส่วนนี้เหมือนเดิม ... */ if (!appState.currentRoom) return; const response = await fetch(`http://localhost:8080/api/hotel-details/${encodeURIComponent(appState.currentHotelName)}/room/${appState.currentRoom.floor}/${appState.currentRoom.number}/status`); const bookedDates = new Set(await response.json()); const monthYear = document.getElementById('month-year'); const calendarDays = document.getElementById('calendar-days'); calendarDays.innerHTML = ''; const month = date.getMonth(); const year = date.getFullYear(); monthYear.textContent = `${date.toLocaleString('th-TH', { month: 'long' })} ${year + 543}`; const firstDayOfMonth = new Date(year, month, 1).getDay(); const daysInMonth = new Date(year, month + 1, 0).getDate(); const dayNamesGrid = document.getElementById('day-names'); if(dayNamesGrid.children.length === 0) { ['อา', 'จ', 'อ', 'พ', 'พฤ', 'ศ', 'ส'].forEach(day => { dayNamesGrid.innerHTML += `<div class="calendar-day-name">${day}</div>`; }); } for (let i = 0; i < firstDayOfMonth; i++) { calendarDays.innerHTML += `<div></div>`; } for (let i = 1; i <= daysInMonth; i++) { const dayDiv = document.createElement('div'); dayDiv.className = 'calendar-day'; dayDiv.textContent = i; const fullDateStr = `${year}-${String(month + 1).padStart(2, '0')}-${String(i).padStart(2, '0')}`; if(bookedDates.has(fullDateStr)) { dayDiv.classList.add('booked'); } else { dayDiv.classList.add('available'); } calendarDays.appendChild(dayDiv); } }
                    function createCard(innerHTML, onClick) { const card = document.createElement('div'); card.className = 'card'; card.innerHTML = innerHTML; card.addEventListener('click', onClick); return card; }
                    document.getElementById('back-to-hotels').addEventListener('click', () => { window.location.hash = ''; });
                    document.getElementById('back-to-rooms').addEventListener('click', () => { window.location.hash = `hotel=${encodeURIComponent(appState.currentHotelName)}`; });
                    document.getElementById('prev-month').addEventListener('click', () => { appState.currentDate.setMonth(appState.currentDate.getMonth() - 1); renderCalendar(appState.currentDate); });
                    document.getElementById('next-month').addEventListener('click', () => { appState.currentDate.setMonth(appState.currentDate.getMonth() + 1); renderCalendar(appState.currentDate); });
                    window.addEventListener('hashchange', handleRouteChange);
                    window.addEventListener('load', handleRouteChange);
                </script>
            </body>
            </html>
            """;

        File indexFile = new File("index.html");
        try (FileWriter writer = new FileWriter(indexFile)) {
            writer.write(htmlContent);
            System.out.println(">>> index.html has been updated to support images. <<<");
        } catch (IOException e) {
            System.err.println("!!! Error updating index.html: " + e.getMessage());
        }
    }
}