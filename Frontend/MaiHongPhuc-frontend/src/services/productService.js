import httpAxios from "./httpAxios";

const BASE_URL = "/api/public";

// ✅ Lấy tất cả sản phẩm (phân trang)
const getAllProducts = async (pageNumber = 0, pageSize = 9) => {
  const res = await httpAxios.get(`${BASE_URL}/products`, {
    params: { pageNumber, pageSize },
  });
  return res.data;
};

// ✅ Lấy chi tiết sản phẩm
const getProductById = async (productId) => {
  const res = await httpAxios.get(`${BASE_URL}/products/${productId}`);
  return res.data;
};

// ✅ Lấy danh mục (chuẩn theo backend của Phúc)
const getCategories = async () => {
  const res = await httpAxios.get(`${BASE_URL}/categories`);
  const data = res.data?.content || [];

  return data.map((c) => ({
    categoryId: c.categoryId,
    categoryName: c.categoryName,
  }));
};

// ✅ Tìm kiếm sản phẩm
const searchProducts = async (keyword) => {
  const res = await httpAxios.get(`${BASE_URL}/products/search`, {
    params: { keyword },
  });
  return res.data?.content || res.data || [];
};

const productService = {
  getAllProducts,
  getProductById,
  getCategories,
  searchProducts,
};

export default productService;
