import { Col, ListGroup } from "react-bootstrap";
import PropTypes from "prop-types";

const OperationCategory = ({ category, onCategoryClick }: { category: string, onCategoryClick: (category: string) => void }) => {

    return (
        <Col md={2} className="bg-body d-flex flex-column p-0">
            <ListGroup defaultActiveKey={`#${category}`} className="flex-grow-1 rounded-0">
                <ListGroup.Item className="py-3" action href="#carModels" onClick={() => onCategoryClick("carModels")}>
                    Car Models
                </ListGroup.Item>
                <ListGroup.Item className="py-3" action href="#vehicles" onClick={() => onCategoryClick("vehicles")}>
                    Vehicles
                </ListGroup.Item>
                <ListGroup.Item className="py-3" action href="#maintenance" onClick={() => onCategoryClick("maintenance")}>
                    Maintenance
                </ListGroup.Item>
                <ListGroup.Item className="py-3" action href="#notes" onClick={() => onCategoryClick("notes")}>
                    Notes
                </ListGroup.Item>
                <ListGroup.Item className="py-3" action href="#reservations" onClick={() => onCategoryClick("reservations")}>
                    Reservations
                </ListGroup.Item>
                <ListGroup.Item className="py-3" action href="#viewReservations" onClick={() => onCategoryClick("viewReservations")}>
                    View Reservations
                </ListGroup.Item>
            </ListGroup>
        </Col>
    );
};

OperationCategory.propTypes = {
    category: PropTypes.string.isRequired,
    onCategoryClick: PropTypes.func.isRequired,
    className: PropTypes.string,
};

export default OperationCategory;