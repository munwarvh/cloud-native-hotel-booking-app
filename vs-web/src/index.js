import React from 'react';
import ReactDOM from 'react-dom';
import './index.css';
import App from './App';

// When running via Docker + nginx proxy, API calls go through the same origin (empty string).
// When running locally via npm start, fall back to localhost ports.
const apiBase = process.env.REACT_APP_API_BASE_URL !== undefined
  ? process.env.REACT_APP_API_BASE_URL
  : "http://localhost:8081";

const hotelBase = process.env.REACT_APP_HOTEL_SERVICE_URL !== undefined
  ? process.env.REACT_APP_HOTEL_SERVICE_URL
  : "http://localhost:8082";

const bookingBase = process.env.REACT_APP_BOOKING_SERVICE_URL !== undefined
  ? process.env.REACT_APP_BOOKING_SERVICE_URL
  : "http://localhost:8083";

// Set base URLs for each microservice
localStorage.setItem("customerServiceURL", apiBase);
localStorage.setItem("hotelServiceURL", hotelBase);
localStorage.setItem("bookingServiceURL", bookingBase);
// Keep baseURL for backward compatibility (points to customer service)
localStorage.setItem("baseURL", apiBase);

ReactDOM.render(
  <React.StrictMode>
    <App />
  </React.StrictMode>,
  document.getElementById('root')
);
