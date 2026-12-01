import { Pagination } from "react-bootstrap";

function Paginacion({ pagina, totalPaginas, onCambiar }) {
    if (totalPaginas <= 1) return null;

    const numeros = [];
    for (let i = 1; i <= totalPaginas; i++) {
        numeros.push(i);
    }

    return (
        <Pagination size="sm" className="mt-3">
            <Pagination.Prev disabled={pagina === 1} onClick={() => onCambiar(pagina - 1)}>&laquo;</Pagination.Prev>
            {numeros.map(numero => (
                <Pagination.Item key={numero} active={numero === pagina} onClick={() => onCambiar(numero)}>
                    {numero}
                </Pagination.Item>
            ))}
            <Pagination.Next disabled={pagina === totalPaginas} onClick={() => onCambiar(pagina + 1)}>&raquo;</Pagination.Next>
        </Pagination>
    );
}

export default Paginacion;
