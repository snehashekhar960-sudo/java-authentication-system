//MongoDB connection


const mongoose = require("mongoose");       //Imports MongoDB library.

const connectDB = async () => {         //Creates asynchronous function.
  try {
    await mongoose.connect(
      "mongodb://127.0.0.1:27017/chatapp"       //Connects Node.js application to MongoDB.
    );

    console.log("MongoDB Connected");
  } catch (error) {
    console.log(error);
  }
};

module.exports = connectDB;



//create message model
const mongoose = require("mongoose");

const messageSchema = new mongoose.Schema({
  username: {
    type: String,
    required: true
  },

  room: {
    type: String,
    required: true
  },

  message: {
    type: String,
    required: true
  }

}, {
  timestamps: true
});

module.exports = mongoose.model(
  "Message",
  messageSchema
);



//API Routes
const express = require("express");
const router = express.Router();

const Message = require("../models/Message");

router.get("/", async (req, res) => {

  const messages =
  await Message.find();

  res.json(messages);

});

module.exports = router;



//Socket logic
const Message =
require("../models/Message");

let onlineUsers = {};

module.exports = (io) => {

  io.on("connection", (socket) => {

    console.log("User Connected");

    socket.on("joinRoom",
    ({ username, room }) => {

      socket.join(room);            //add user to chat room

      onlineUsers[socket.id] =
      username;         //stores active user

      io.emit(
        "onlineUsers",
        Object.values(onlineUsers)
      );

    });

    socket.on("sendMessage",        //listens when user sends message
    async (data) => {

      const newMessage =
      await Message.create(data);       //stores messag into MongoDB

      io.to(data.room)          //Sends message only to users in that room.
      .emit(
        "receiveMessage",
        newMessage
      );

    });

    socket.on("disconnect", () => {

      delete onlineUsers[socket.id];        //Removes user when disconnected.

      io.emit(
        "onlineUsers",
        Object.values(onlineUsers)
      );

      console.log(
        "User Disconnected"
      );

    });

  });

};



//Main Server
const express = require("express");
const http = require("http");
const cors = require("cors");

const { Server } =
require("socket.io");

const connectDB =
require("./config/db");

const socketHandler =
require("./socket/socketHandler");

const messageRoutes =
require("./routes/messageRoutes");

const app = express();

app.use(cors());

app.use(express.json());

connectDB();

app.use(
"/api/messages",
messageRoutes
);

const server =
http.createServer(app);

const io =
new Server(server, {
  cors: {
    origin: "*"
  }
});

socketHandler(io);

server.listen(5000, () => {
  console.log(
   "Server Running"
  );
});




//chat.js
import React,
{ useState } from "react";

import io from "socket.io-client";

const socket =
io("http://localhost:5000");

function Chat() {

const [username,
setUsername]
= useState("");

const [room,
setRoom]
= useState("");

const [message,
setMessage]
= useState("");

const [messages,
setMessages]
= useState([]);

const joinRoom = () => {

socket.emit(
"joinRoom",
{
 username,
 room
}
);

};

const sendMessage = () => {

socket.emit(
"sendMessage",
{
 username,
 room,
 message
}
);

setMessage("");

};

socket.on(
"receiveMessage",
(data) => {

setMessages(
(prev)=>
[...prev,data]
);

});

return (

<div>

<h2>Chat App</h2>

<input
placeholder="Username"
onChange={(e)=>
setUsername(
e.target.value
)}
/>

<input
placeholder="Room"
onChange={(e)=>
setRoom(
e.target.value
)}
/>

<button
onClick={joinRoom}>
Join
</button>

<br/><br/>

<input
value={message}
onChange={(e)=>
setMessage(
e.target.value
)}
/>

<button
onClick={sendMessage}>
Send
</button>

{
messages.map(
(msg,index)=>(
<div key={index}>
<b>
{msg.username}
</b>
:
{msg.message}
</div>
))
}
</div>
);
}
export default Chat;



//app.js
import Chat from "./Chat";
function App() 
{
  return <Chat />;
}
export default App;