import {Container} from "react-bootstrap";


function Error ({error}: {error: string}) {
    return (
        <Container fluid className="py-5 d-flex flex-column align-items-center justify-content-start bg-dark error">
            <h1 className="text-danger mt-5">Error</h1>
            <h3 className="text-light">{error}</h3>
        </Container>
    );
}

export default Error;