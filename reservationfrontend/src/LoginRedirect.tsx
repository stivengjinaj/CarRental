import { useEffect } from "react";
import {Container, Spinner} from "react-bootstrap";

const LoginRedirect = () => {
    useEffect(() => {
        window.location.href = "http://localhost:8084/me";
    }, []);

    return (
        <Container fluid className="min-vh-100 d-flex flex-column justify-content-center align-items-center">
            <Spinner animation="border" variant="primary" />
        </Container>
    );
};

export default LoginRedirect;
