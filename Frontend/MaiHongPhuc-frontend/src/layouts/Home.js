import Recommended from "../pages/home/Recommended";
import Slider from "../pages/home/Slider";
import "bootstrap/dist/css/bootstrap.min.css";

function Home(props) { 
  return ( 
    <> 
       <Slider/>
       <Recommended/>
    </> 
  ); 
} 
export default Home; 