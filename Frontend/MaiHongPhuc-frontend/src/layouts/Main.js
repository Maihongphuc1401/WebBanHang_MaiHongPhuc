import React from "react";
import { Route, Routes } from "react-router-dom";
import Home from "./Home";
import ProductDetail from "../pages/home/ProductDetail"; // ✅ đúng đường dẫn
import Recommended from "../pages/home/Recommended"; // ✅ đúng đường dẫn
import CartPage from "../pages/cart/CartPage";
import Login from "../pages/auth/Login";
import Register from "../pages/auth/Register";
import ProfilePage from "../pages/user/ProfilePage"; // Sửa đường dẫn import
const Main = () => (
  <main>
    <Routes>
      <Route path="/" element={<Home />} />
      <Route path="/" element={<Recommended />} />
      <Route path="/product/:id" element={<ProductDetail />} />
      <Route path="/cart" element={<CartPage />} />
      <Route path="/login" element={<Login />} />
      <Route path="/register" element={<Register />} />
      <Route path="/profile" element={<ProfilePage />} />
    </Routes>
  </main>
);
export default Main;