import {Container, Spinner} from "react-bootstrap";

function Loading() {
    return (
        <Container className="d-flex justify-content-center align-items-center vh-100">
            <Spinner animation="border" variant="primary" />
        </Container>
    );
}

export default Loading;