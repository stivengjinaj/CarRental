import {Container} from "react-bootstrap";


function NotFound() {
    return (
        <Container fluid className="d-flex justify-content-center align-items-center min-vh-100" style={{backgroundColor: '#242424'}}>
            <div className="d-flex flex-column align-items-center">
                <h1 className="text-light">404: Page Not Found</h1>
                <h3 className="text-light">Go to <a href="/ui/" className="text-decoration-underline">home</a></h3>
            </div>
        </Container>
    );
}

export default NotFound;