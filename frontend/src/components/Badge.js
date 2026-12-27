import { ROLES } from '../format';

/** An office ID card. The role decides the colour. */
export default function Badge({ person, children, hanging }) {
  const initials = person.name.split(' ').map((word) => word[0]).slice(0, 2).join('');
  return (
    <div className={`badge ${person.role} ${hanging ? 'hanging' : ''}`}>
      <div className="badge-top"><i className="slot" />{ROLES[person.role]}</div>
      <div className="face" aria-hidden="true">{initials}</div>
      <b className="badge-name">{person.name}</b>
      <span>{person.department}</span>
      {children}
      <Barcode text={person.code} />
      <span className="code">{person.code}</span>
    </div>
  );
}

/** Not a real barcode, but every ID gets its own pattern. */
function Barcode({ text }) {
  const bars = [...text.repeat(4)].slice(0, 22).map((letter, i) => (letter.charCodeAt(0) * (i + 3)) % 4 + 1);
  return <div className="barcode" aria-hidden="true">{bars.map((width, i) => <i key={i} style={{ flexGrow: width }} />)}</div>;
}
